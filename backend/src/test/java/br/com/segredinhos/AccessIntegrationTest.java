package br.com.segredinhos;

import br.com.segredinhos.access.AccessService;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.File;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"app.access.secure-cookie=false", "spring.profiles.active=test", "debug=false", "logging.level.org.springframework=INFO"})
class AccessIntegrationTest {
    // Dados sintéticos exclusivos desta base de testes, nunca usados no sistema operacional.
    private static final String PIN = "73918462";
    private static final String NEXT_PIN = "82649173";
    private static final AdjustableClock CLOCK = new AdjustableClock();
    private static final EmbeddedPostgres POSTGRES = database();

    static EmbeddedPostgres database() {
        try {
            var postgres = EmbeddedPostgres.builder().setPort(0)
                .setOverrideWorkingDirectory(new File("../.cache/embedded-pg"))
                .setDataDirectory(new File("../.cache/tmp/postgres-test-" + java.util.UUID.randomUUID()))
                .setServerConfig("listen_addresses", "127.0.0.1")
                .setServerConfig("timezone", "America/Araguaina")
                .setPGStartupWait(Duration.ofSeconds(60)).start();
            try (var connection = postgres.getPostgresDatabase().getConnection(); var statement = connection.createStatement()) {
                // Papel restrito na instância descartável de testes; nenhum segredo operacional.
                statement.execute("CREATE ROLE segredinhos_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS");
            }
            return postgres;
        } catch (Exception error) { throw new ExceptionInInitializerError(error); }
    }

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("segredinhos_app", "postgres"));
        registry.add("spring.datasource.username", () -> "segredinhos_app");
        registry.add("spring.datasource.password", () -> "");
        registry.add("spring.flyway.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.flyway.user", () -> "postgres");
        registry.add("spring.flyway.password", () -> "");
    }

    @TestConfiguration
    static class TimeConfiguration {
        @Bean @Primary Clock testClock() { return CLOCK; }
    }

    @Autowired AccessService access;
    @Autowired JdbcTemplate jdbc;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper json;
    @Autowired br.com.segredinhos.purchases.PurchaseService purchases;
    @Autowired br.com.segredinhos.purchases.PurchaseRepository purchaseRepo;
    @Autowired br.com.segredinhos.purchases.StockController stock;
    @Value("${local.server.port}") int port;

    @BeforeEach
    void reset() {
        CLOCK.now.set(Instant.now());
        jdbc.update("DELETE FROM spring_session");
        jdbc.update("UPDATE access_state SET pin_hash=NULL, credential_version=0, failures=0, window_started_at=NULL, blocked_until=NULL WHERE id=1");
    }

    @Test
    void databaseHasApprovedCatalogsAndNoDefaultPin() throws Exception {
        assertThat(jdbc.queryForObject("SELECT current_user", String.class)).isEqualTo("segredinhos_app");
        assertThat(jdbc.queryForObject("SELECT rolsuper OR rolcreatedb OR rolcreaterole OR rolbypassrls FROM pg_roles WHERE rolname=current_user", Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT has_table_privilege(current_user, 'flyway_schema_history', 'UPDATE')", Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT pin_hash FROM access_state WHERE id=1", String.class)).isNull();
        assertThat(jdbc.queryForList("SELECT tablename FROM pg_tables WHERE schemaname='public'", String.class))
            .containsExactlyInAnyOrder("access_state", "spring_session", "spring_session_attributes", "flyway_schema_history", "ingredients", "ingredient_packages", "markets", "molds", "purchases", "purchase_items", "stock_lots", "stock_movements", "purchase_operations");
        var browser = new Browser();
        assertThat(browser.login(PIN).statusCode()).isEqualTo(503);
        assertThat(browser.get("/api/foundation").statusCode()).isEqualTo(401);
    }

    @Test
    void csrfAndAuthenticationProtectRoutesAndLoginRotatesSession() throws Exception {
        access.administer(PIN, false);
        var browser = new Browser();
        assertThat(browser.post("/api/auth/login", "{\"pin\":\"" + PIN + "\"}", false).statusCode()).isEqualTo(403);
        assertThat(browser.get("/api/foundation").statusCode()).isEqualTo(401);
        browser.csrf();
        var previousCookie = browser.cookies.getCookieStore().getCookies().getFirst().getValue();
        assertThat(browser.login(PIN).statusCode()).isEqualTo(200);
        assertThat(browser.cookies.getCookieStore().getCookies().getFirst().getValue()).isNotEqualTo(previousCookie);
        var foundation = browser.get("/api/foundation");
        assertThat(foundation.statusCode()).isEqualTo(200);
        assertThat(foundation.body()).contains("America/Araguaina", "BRL", "pt-BR");
        assertThat(foundation.headers().firstValue("cache-control").orElse("")).contains("no-store");
        assertThat(browser.post("/api/auth/logout", null, true).statusCode()).isEqualTo(204);
        assertThat(browser.get("/api/foundation").statusCode()).isEqualTo(401);
    }

    @Test
    void hashesPinAndPersistsFailedAttemptsUntilWindowExpires() throws Exception {
        access.administer(PIN, false);
        var hash = jdbc.queryForObject("SELECT pin_hash FROM access_state WHERE id=1", String.class);
        assertThat(hash).startsWith("$argon2id$").doesNotContain(PIN);
        assertThat(encoder.matches(PIN, hash)).isTrue();
        var browser = new Browser();
        for (int attempt = 0; attempt < 4; attempt++) assertThat(browser.login(NEXT_PIN).statusCode()).isEqualTo(401);
        assertThat(browser.login(NEXT_PIN).statusCode()).isEqualTo(429);
        assertThat(browser.login(PIN).statusCode()).isEqualTo(429);
        assertThat(jdbc.queryForObject("SELECT failures FROM access_state WHERE id=1", Integer.class)).isEqualTo(5);
        CLOCK.advance(Duration.ofMinutes(16));
        assertThat(browser.login(PIN).statusCode()).isEqualTo(200);
    }

    @Test
    void concurrentAttemptsCannotBypassTheGlobalLimit() {
        access.administer(PIN, false);
        var tasks = java.util.stream.IntStream.range(0, 8)
            .mapToObj(index -> CompletableFuture.supplyAsync(() -> access.authenticate(NEXT_PIN).status())).toList();
        List<AccessService.Status> results = tasks.stream().map(CompletableFuture::join).toList();
        assertThat(results.stream().filter(status -> status == AccessService.Status.INVALID).count()).isEqualTo(4);
        assertThat(results.stream().filter(status -> status == AccessService.Status.BLOCKED).count()).isEqualTo(4);
        assertThat(jdbc.queryForObject("SELECT failures FROM access_state WHERE id=1", Integer.class)).isEqualTo(5);
    }

    @Test
    void idleAndAbsoluteExpirationDenyPreviouslyAuthenticatedSessions() throws Exception {
        access.administer(PIN, false);
        var browser = new Browser();
        assertThat(browser.login(PIN).statusCode()).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM spring_session WHERE principal_name='Esther'", Integer.class)).isEqualTo(1);
        // Spring Session deriva a expiração da última atividade, não só da coluna usada na limpeza.
        jdbc.update("UPDATE spring_session SET last_access_time=0, expiry_time=0");
        assertThat(browser.get("/api/foundation").statusCode()).isEqualTo(401);
        assertThat(browser.login(PIN).statusCode()).isEqualTo(200);
        CLOCK.advance(Duration.ofHours(13));
        assertThat(browser.get("/api/foundation").statusCode()).isEqualTo(401);
    }

    @Test
    void administrativeRecoveryRevokesAllDevicesAndRefusesReinitialization() throws Exception {
        access.administer(PIN, false);
        assertThatThrownBy(() -> access.administer(NEXT_PIN, false)).isInstanceOf(IllegalStateException.class);
        var first = new Browser();
        var second = new Browser();
        assertThat(first.login(PIN).statusCode()).isEqualTo(200);
        assertThat(second.login(PIN).statusCode()).isEqualTo(200);
        access.administer(NEXT_PIN, true);
        assertThat(first.get("/api/foundation").statusCode()).isEqualTo(401);
        assertThat(second.get("/api/foundation").statusCode()).isEqualTo(401);
        assertThat(first.login(PIN).statusCode()).isEqualTo(401);
        assertThat(first.login(NEXT_PIN).statusCode()).isEqualTo(200);
    }

    @Test
    void changePinRequiresCurrentPinAndRevokesAllDevices() throws Exception {
        access.administer(PIN, false);
        var first = new Browser();
        var second = new Browser();
        first.login(PIN); second.login(PIN);
        var changed = first.post("/api/auth/change-pin", "{\"currentPin\":\"" + PIN + "\",\"nextPin\":\"" + NEXT_PIN + "\"}", true);
        assertThat(changed.statusCode()).isEqualTo(204);
        assertThat(second.get("/api/foundation").statusCode()).isEqualTo(401);
        assertThat(first.login(PIN).statusCode()).isEqualTo(401);
        assertThat(first.login(NEXT_PIN).statusCode()).isEqualTo(200);
    }

    @Test
    void validatesInputAndNeverReflectsPinInErrors() throws Exception {
        access.administer(PIN, false);
        var browser = new Browser();
        var response = browser.post("/api/auth/login", "{\"pin\":\"123\"}", true);
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).doesNotContain("123", "stackTrace", "pin_hash");
    }

    @Test
    void catalogsPersistValidateAndPreserveReferences() throws Exception {
        // Todos os nomes, marcas e rendimentos abaixo são fixtures da base descartável.
        access.administer(PIN, false);
        var browser = new Browser();
        for (String route : List.of("ingredients", "markets", "molds", "flavors")) {
            assertThat(browser.get("/api/catalogs/"+route).statusCode()).isEqualTo(401);
            assertThat(browser.post("/api/catalogs/"+route, "{}", true).statusCode()).isEqualTo(401);
        }
        browser.login(PIN);
        String ingredient = "{\"name\":\"Ingrediente teste\",\"brand\":\"Marca teste\",\"baseUnit\":\"g\",\"active\":true}";
        assertThat(browser.post("/api/catalogs/ingredients", ingredient, false).statusCode()).isEqualTo(403);
        var created = browser.post("/api/catalogs/ingredients", ingredient, true);
        assertThat(created.statusCode()).isEqualTo(201);
        String id = json.readTree(created.body()).get("id").asString();
        String packages = "/api/catalogs/ingredients/"+id+"/packages";
        assertThat(browser.post("/api/catalogs/ingredients", ingredient.toUpperCase().replace("NAME","name").replace("BRAND","brand").replace("BASEUNIT","baseUnit").replace("ACTIVE","active").replace("TRUE","true").replace("\"G\"","\"g\""), true).statusCode()).isEqualTo(409);
        assertThat(browser.post(packages, "{\"description\":\"Pacote teste\",\"content\":\"1.25\",\"unit\":\"kg\",\"active\":true}", true).statusCode()).isEqualTo(201);
        var listed = json.readTree(browser.get(packages).body()).get(0);
        assertThat(new java.math.BigDecimal(listed.get("baseContent").asString())).isEqualByComparingTo("1250");
        String packageId = listed.get("id").asString();
        assertThat(browser.post(packages, "{\"description\":\"Incompatível\",\"content\":1,\"unit\":\"L\",\"active\":true}", true).statusCode()).isEqualTo(400);
        assertThat(browser.post(packages, "{\"description\":\"Inválido\",\"content\":0,\"unit\":\"g\",\"active\":true}", true).statusCode()).isEqualTo(400);
        assertThat(browser.put(packages+"/"+packageId,"{\"description\":\"Pacote teste\",\"content\":2,\"unit\":\"kg\",\"active\":false}").statusCode()).isEqualTo(400);
        assertThat(browser.put(packages+"/"+packageId,"{\"description\":\"Pacote teste\",\"content\":1.25,\"unit\":\"kg\",\"active\":false}").statusCode()).isEqualTo(200);
        assertThat(browser.put("/api/catalogs/ingredients/"+id,ingredient.replace("true","false")).statusCode()).isEqualTo(200);
        assertThat(jdbc.queryForObject("SELECT active FROM ingredients WHERE id=?", Boolean.class,java.util.UUID.fromString(id))).isFalse();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ingredient_packages WHERE ingredient_id=?",Integer.class,java.util.UUID.fromString(id))).isEqualTo(1);
        assertThat(browser.put("/api/catalogs/ingredients/"+id,ingredient.replace("\"g\"","\"ml\"")).statusCode()).isEqualTo(400);
        var anotherBrowser = new Browser(); anotherBrowser.login(PIN);
        assertThat(anotherBrowser.get(packages).body()).contains(packageId);
        assertThat(anotherBrowser.get("/api/catalogs/flavors").body()).contains("Chocolate","Doce de Leite");
        assertThat(jdbc.queryForObject("SELECT has_table_privilege(current_user,'ingredients','DELETE')",Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT has_table_privilege(current_user,'ingredients','TRUNCATE')",Boolean.class)).isFalse();
    }

    @Test
    void marketsMoldsAndUnitsEnforceCatalogRules() throws Exception {
        access.administer(PIN,false); var browser = new Browser(); browser.login(PIN);
        String market="{\"name\":\"Mercado teste\",\"branch\":null,\"active\":true}";
        assertThat(browser.post("/api/catalogs/markets",market,true).statusCode()).isEqualTo(201);
        assertThat(browser.post("/api/catalogs/markets",market.replace("null","\"  \""),true).statusCode()).isEqualTo(409);
        assertThat(browser.post("/api/catalogs/markets",market.replace("null","\"Filial teste\""),true).statusCode()).isEqualTo(201);
        String mold="{\"code\":\"TESTE-01\",\"yieldUnits\":12,\"active\":true}";
        assertThat(browser.post("/api/catalogs/molds",mold,true).statusCode()).isEqualTo(201);
        assertThat(browser.post("/api/catalogs/molds",mold.replace("TESTE","teste"),true).statusCode()).isEqualTo(409);
        for(String value:List.of("0","-1","1.5","2147483648")) assertThat(browser.post("/api/catalogs/molds",mold.replace(":12",":"+value),true).statusCode()).isEqualTo(400);
        for(String unit:List.of("ml","un")) {
            var response=browser.post("/api/catalogs/ingredients","{\"name\":\"Teste "+unit+"\",\"brand\":\"Teste\",\"baseUnit\":\""+unit+"\",\"active\":true}",true);
            String id=json.readTree(response.body()).get("id").asString();
            String path="/api/catalogs/ingredients/"+id+"/packages";
            assertThat(browser.post(path,"{\"description\":\"Teste\",\"content\":2,\"unit\":\""+(unit.equals("ml")?"L":"un")+"\",\"active\":true}",true).statusCode()).isEqualTo(201);
            assertThat(new java.math.BigDecimal(json.readTree(browser.get(path).body()).get(0).get("baseContent").asString())).isEqualByComparingTo(unit.equals("ml")?"2000":"2");
        }
        assertThat(browser.post("/api/catalogs/ingredients","{}",true).statusCode()).isEqualTo(400);
        assertThat(browser.get("/api/catalogs/ingredients/not-a-uuid/packages").statusCode()).isEqualTo(400);
        assertThat(browser.get("/api/catalogs/ingredients/"+java.util.UUID.randomUUID()+"/packages").statusCode()).isEqualTo(404);
    }

    // Fixtures aleatórias exclusivas do PostgreSQL descartável. Nunca na base operacional.
    record PurchaseFixture(java.util.UUID market,java.util.UUID ingredient,java.util.UUID pack) { }
    PurchaseFixture fixture(String base,String unit,String content) {
        var m=java.util.UUID.randomUUID(); var i=java.util.UUID.randomUUID(); var p=java.util.UUID.randomUUID();
        jdbc.update("INSERT INTO markets(id,name,branch) VALUES (?,?,'')",m,"Mercado teste "+m);
        jdbc.update("INSERT INTO ingredients(id,name,brand,base_unit) VALUES (?,?,'Marca teste',?)",i,"Ingrediente teste "+i,base);
        jdbc.update("INSERT INTO ingredient_packages(id,ingredient_id,description,content,unit) VALUES (?,?,'Pacote teste',?,?)",p,i,new java.math.BigDecimal(content),unit);
        return new PurchaseFixture(m,i,p);
    }
    java.util.UUID draft(PurchaseFixture f,java.time.LocalDate day) {
        var id=java.util.UUID.randomUUID();
        purchases.create(java.util.UUID.randomUUID(),new br.com.segredinhos.purchases.PurchaseController.Draft(id,f.market(),day));
        return id;
    }
    void add(java.util.UUID id,PurchaseFixture f,String count,String price,java.time.LocalDate expiry,long revision) {
        purchases.item(java.util.UUID.randomUUID(),id,java.util.UUID.randomUUID(),new br.com.segredinhos.purchases.PurchaseController.Item(f.ingredient(),f.pack(),new java.math.BigDecimal(count),new java.math.BigDecimal(price),expiry,revision));
    }
    @Test
    void purchaseDraftEditingConfirmationAndReversalArePersistentAndIdempotent() throws Exception {
        var f=fixture("g","kg","1.25"); var day=java.time.LocalDate.now(java.time.ZoneId.of("America/Araguaina"));
        var id=draft(f,day); var item=java.util.UUID.randomUUID(); var key=java.util.UUID.randomUUID();
        var input=new br.com.segredinhos.purchases.PurchaseController.Item(f.ingredient(),f.pack(),new java.math.BigDecimal("2"),new java.math.BigDecimal("12.35"),day.plusDays(10),0);
        purchases.item(key,id,item,input); purchases.item(key,id,item,input);
        assertThat(purchaseRepo.items(id)).hasSize(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_lots WHERE ingredient_id=?",Integer.class,f.ingredient())).isZero();
        purchases.item(java.util.UUID.randomUUID(),id,item,new br.com.segredinhos.purchases.PurchaseController.Item(f.ingredient(),f.pack(),new java.math.BigDecimal("3"),new java.math.BigDecimal("12.35"),day.plusDays(10),1));
        purchases.remove(java.util.UUID.randomUUID(),id,item,new br.com.segredinhos.purchases.PurchaseController.Revision(2));
        assertThat(purchaseRepo.items(id)).isEmpty();
        add(id,f,"2","12.35",day.plusDays(10),3);
        assertThat(purchaseRepo.detail(id).get("total")).isEqualTo("24.70");
        var confirmKey=java.util.UUID.randomUUID(); var rev=new br.com.segredinhos.purchases.PurchaseController.Revision(4);
        purchases.confirm(confirmKey,id,rev); purchases.confirm(confirmKey,id,rev); purchases.confirm(java.util.UUID.randomUUID(),id,rev);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_lots WHERE ingredient_id=?",Integer.class,f.ingredient())).isEqualTo(1);
        assertThat(new java.math.BigDecimal(((java.util.List<java.util.Map<String,Object>>)stock.lots(f.ingredient()).get("lots")).getFirst().get("balance").toString())).isEqualByComparingTo("2500");
        jdbc.update("UPDATE ingredients SET name='Renomeado teste',brand='Outra marca teste',active=FALSE WHERE id=?",f.ingredient());
        jdbc.update("UPDATE markets SET name='Outro mercado teste',active=FALSE WHERE id=?",f.market());
        jdbc.update("UPDATE ingredient_packages SET description='Outra descrição teste',active=FALSE WHERE id=?",f.pack());
        assertThat(purchaseRepo.items(id).getFirst().get("brand")).isEqualTo("Marca teste");
        assertThat(purchaseRepo.items(id).getFirst().get("description")).isEqualTo("Pacote teste");
        assertThat(purchaseRepo.detail(id).get("marketName").toString()).startsWith("Mercado teste");
        var reverseKey=java.util.UUID.randomUUID(); var reverseRev=new br.com.segredinhos.purchases.PurchaseController.Revision(5);
        purchases.reverse(reverseKey,id,reverseRev); purchases.reverse(reverseKey,id,reverseRev); purchases.reverse(java.util.UUID.randomUUID(),id,reverseRev);
        assertThat(purchaseRepo.detail(id).get("status")).isEqualTo("REVERSED");
        assertThat(jdbc.queryForObject("SELECT sum(m.quantity) FROM stock_movements m JOIN stock_lots l ON l.id=m.lot_id WHERE l.ingredient_id=?",java.math.BigDecimal.class,f.ingredient())).isEqualByComparingTo("0");
        assertThat(purchaseRepo.items(id)).hasSize(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_movements m JOIN stock_lots l ON l.id=m.lot_id WHERE l.ingredient_id=?",Integer.class,f.ingredient())).isEqualTo(2);
    }
    @Test
    void stockBoundariesUseBusinessDateAndSeparateEveryAcquisition() {
        CLOCK.now.set(Instant.parse("2026-11-16T03:00:00Z"));
        var day=java.time.LocalDate.of(2026,11,16); var f=fixture("ml","L","0.125"); var zero=fixture("un","un","1"); var id=draft(f,day.minusDays(5));
        int[] offsets={-1,0,1,15,16};
        for(int n=0;n<offsets.length;n++) add(id,f,"2",n==0?"1.23":"2.00",day.plusDays(offsets[n]),n);
        purchases.confirm(java.util.UUID.randomUUID(),id,new br.com.segredinhos.purchases.PurchaseController.Revision(5));
        var balances=(java.util.List<java.util.Map<String,Object>>)stock.stock().get("ingredients");
        var row=balances.stream().filter(b->b.get("id").equals(f.ingredient())).findFirst().orElseThrow();
        assertThat(new java.math.BigDecimal(row.get("registered").toString())).isEqualByComparingTo("1250");
        assertThat(new java.math.BigDecimal(row.get("usable").toString())).isEqualByComparingTo("750");
        assertThat(new java.math.BigDecimal(row.get("expired").toString())).isEqualByComparingTo("500");
        assertThat(new java.math.BigDecimal(row.get("nearExpiry").toString())).isEqualByComparingTo("500");
        assertThat(balances.stream().filter(b->b.get("id").equals(zero.ingredient())).findFirst().orElseThrow().get("registered")).isEqualTo("0");
        assertThat(((java.util.List<?>)stock.lots(f.ingredient()).get("lots"))).hasSize(5);
        assertThat(stock.alerts().stream().filter(b->b.get("ingredientId").equals(f.ingredient()))).hasSize(4);
        CLOCK.now.set(Instant.parse("2026-11-16T02:59:59Z"));
        assertThat(stock.stock().get("date")).isEqualTo(day.minusDays(1));
    }
    @Test
    void concurrentConfirmationsAndEditsCannotDuplicateOrOverwriteStock() {
        var f=fixture("un","un","3"); var day=java.time.LocalDate.now(java.time.ZoneId.of("America/Araguaina")); var id=draft(f,day); add(id,f,"4","0.10",day.plusDays(20),0);
        var tasks=java.util.stream.IntStream.range(0,4).mapToObj(n->CompletableFuture.runAsync(()->purchases.confirm(java.util.UUID.randomUUID(),id,new br.com.segredinhos.purchases.PurchaseController.Revision(1)))).toList();
        tasks.forEach(CompletableFuture::join);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_lots WHERE ingredient_id=?",Integer.class,f.ingredient())).isEqualTo(1);
        assertThat(purchaseRepo.detail(id).get("total")).isEqualTo("0.40");
        var draft=draft(f,day);
        var edits=java.util.stream.IntStream.range(0,2).mapToObj(n->CompletableFuture.supplyAsync(()->{
            try { add(draft,f,"1","1",day.plusDays(1),0);return true; } catch(org.springframework.web.server.ResponseStatusException e) { assertThat(e.getStatusCode().value()).isEqualTo(409);return false; }
        })).toList();
        assertThat(edits.stream().map(CompletableFuture::join).filter(Boolean::booleanValue).count()).isEqualTo(1);
    }
    @Test
    void confirmationRollbackAndConsumedLotReversalLeaveNoPartialChanges() {
        var f=fixture("g","g","10"); var other=fixture("g","g","10"); var day=java.time.LocalDate.now(java.time.ZoneId.of("America/Araguaina")); var id=draft(f,day);
        add(id,f,"1","1",day.plusDays(1),0);add(id,other,"1","1",day.plusDays(2),1);
        jdbc.update("UPDATE ingredient_packages SET active=FALSE WHERE id=?",other.pack());
        assertThatThrownBy(()->purchases.confirm(java.util.UUID.randomUUID(),id,new br.com.segredinhos.purchases.PurchaseController.Revision(2))).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_lots l JOIN purchase_items i ON i.id=l.purchase_item_id WHERE i.purchase_id=?",Integer.class,id)).isZero();
        assertThat(purchaseRepo.detail(id).get("status")).isEqualTo("DRAFT");
        jdbc.update("UPDATE ingredient_packages SET active=TRUE WHERE id=?",other.pack());
        purchases.confirm(java.util.UUID.randomUUID(),id,new br.com.segredinhos.purchases.PurchaseController.Revision(2));
        var lot=jdbc.queryForObject("SELECT id FROM stock_lots WHERE ingredient_id=?",java.util.UUID.class,other.ingredient());
        jdbc.update("INSERT INTO stock_movements(id,lot_id,type,quantity,occurred_at) VALUES (?,?,'CONSUMPTION',-1,now())",java.util.UUID.randomUUID(),lot);
        assertThatThrownBy(()->purchases.reverse(java.util.UUID.randomUUID(),id,new br.com.segredinhos.purchases.PurchaseController.Revision(3))).isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        assertThat(purchaseRepo.detail(id).get("status")).isEqualTo("CONFIRMED");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_movements WHERE type='REVERSAL' AND lot_id IN (SELECT l.id FROM stock_lots l JOIN purchase_items i ON i.id=l.purchase_item_id WHERE i.purchase_id=?)",Integer.class,id)).isZero();
        assertThatThrownBy(()->jdbc.update("INSERT INTO stock_movements(id,lot_id,type,quantity,occurred_at) VALUES (?,?,'CONSUMPTION',-999,now())",java.util.UUID.randomUUID(),lot)).isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }
    @Test
    void purchaseApisValidateRequestsAndPreserveAuthentication() throws Exception {
        var browser=new Browser();var f=fixture("g","g","1");var day=java.time.LocalDate.now(java.time.ZoneId.of("America/Araguaina"));var id=java.util.UUID.randomUUID();var key=java.util.UUID.randomUUID();
        for(String path:List.of("/api/purchases","/api/stock","/api/stock/alerts","/api/stock/"+f.ingredient())) assertThat(browser.get(path).statusCode()).isEqualTo(401);
        access.administer(PIN,false);browser.login(PIN);
        String draft="{\"id\":\""+id+"\",\"marketId\":\""+f.market()+"\",\"date\":\""+day+"\"}";
        assertThat(browser.write("/api/purchases","POST",draft,key,false).statusCode()).isEqualTo(403);
        assertThat(browser.write("/api/purchases","POST",draft,key,true).statusCode()).isEqualTo(201);
        assertThat(browser.write("/api/purchases","POST",draft,key,true).statusCode()).isEqualTo(201);
        assertThat(browser.write("/api/purchases","POST",draft.replace(day.toString(),day.minusDays(1).toString()),key,true).statusCode()).isEqualTo(409);
        assertThat(browser.get("/api/purchases/"+id).body()).contains("DRAFT",f.market().toString());
        var second=new Browser();second.login(PIN);assertThat(second.get("/api/purchases/"+id).body()).contains(id.toString());
        String item="{\"ingredientId\":\""+f.ingredient()+"\",\"packageId\":\""+f.pack()+"\",\"packages\":1,\"packagePrice\":\"1.23\",\"expiryDate\":\""+day+"\",\"revision\":0}";
        String itemPath="/api/purchases/"+id+"/items/"+java.util.UUID.randomUUID();
        for(String invalid:List.of(item.replace("\"packages\":1","\"packages\":1.5"),item.replace("\"1.23\"","\"0\""),item.replace("\"1.23\"","\"1.234\""),item.replace(day.toString(),day.minusDays(1).toString()))) assertThat(browser.write(itemPath,"PUT",invalid,java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(400);
        jdbc.update("UPDATE ingredients SET active=FALSE WHERE id=?",f.ingredient());
        assertThat(browser.write(itemPath,"PUT",item,java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(400);
        assertThat(browser.write("/api/purchases/"+id+"/confirm","POST","{\"revision\":0}",java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(400);
        assertThat(browser.write("/api/purchases","POST",draft.replace(id.toString(),java.util.UUID.randomUUID().toString()).replace(day.toString(),day.plusDays(1).toString()),java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(400);
        jdbc.update("UPDATE markets SET active=FALSE WHERE id=?",f.market());
        assertThat(browser.write("/api/purchases","POST",draft.replace(id.toString(),java.util.UUID.randomUUID().toString()),java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(400);
        jdbc.update("UPDATE markets SET active=TRUE WHERE id=?",f.market());
        jdbc.update("UPDATE ingredients SET active=TRUE WHERE id=?",f.ingredient());
        assertThat(browser.write(itemPath,"PUT",item,java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(200);
        assertThat(json.readTree(browser.get("/api/purchases/"+id).body()).get("items").get(0).get("expiryDate").asString()).isEqualTo(day.toString());
        assertThat(browser.write("/api/purchases/"+id+"/confirm","POST","{\"revision\":1}",java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(200);
        assertThat(browser.get("/api/purchases/"+id).body()).contains("CONFIRMED");
        assertThat(browser.get("/api/stock").statusCode()).isEqualTo(200);
        var lotResponse=browser.get("/api/stock/"+f.ingredient());
        assertThat(lotResponse.statusCode()).isEqualTo(200);
        assertThat(json.readTree(lotResponse.body()).get("lots").get(0).get("expiryDate").asString()).isEqualTo(day.toString());
        assertThat(browser.get("/api/stock/alerts").statusCode()).isEqualTo(200);
        assertThat(browser.write("/api/purchases/"+id+"/reverse","POST","{\"revision\":2}",java.util.UUID.randomUUID(),true).statusCode()).isEqualTo(200);
        assertThat(browser.get("/api/purchases/"+id).body()).contains("REVERSED");
    }

    class Browser {
        final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();
        String token;
        String header;

        HttpResponse<String> get(String path) throws Exception {
            return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
        }

        void csrf() throws Exception {
            var body = json.readTree(get("/api/auth/csrf").body());
            token = body.get("token").asString(); header = body.get("headerName").asString();
        }

        HttpResponse<String> post(String path, String body, boolean withCsrf) throws Exception {
            var builder = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).header("Content-Type", "application/json");
            if (withCsrf) { csrf(); builder.header(header, token); }
            return client.send(builder.POST(body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> login(String pin) throws Exception { return post("/api/auth/login", "{\"pin\":\"" + pin + "\"}", true); }
        HttpResponse<String> put(String path,String body) throws Exception {
            csrf();
            return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).header("Content-Type","application/json").header(header,token).PUT(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        }
        HttpResponse<String> write(String path,String method,String body,java.util.UUID key,boolean withCsrf) throws Exception {
            var builder=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+path)).header("Content-Type","application/json").header("Idempotency-Key",key.toString());
            if(withCsrf) { csrf();builder.header(header,token); }
            return client.send(builder.method(method,HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        }
    }

    static class AdjustableClock extends Clock {
        final AtomicReference<Instant> now = new AtomicReference<>(Instant.now());
        void advance(Duration duration) { now.updateAndGet(instant -> instant.plus(duration)); }
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now.get(); }
    }
}
