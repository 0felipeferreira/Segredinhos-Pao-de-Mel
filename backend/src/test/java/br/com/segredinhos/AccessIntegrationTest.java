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
    @Value("${local.server.port}") int port;

    @BeforeEach
    void reset() {
        CLOCK.now.set(Instant.now());
        jdbc.update("DELETE FROM spring_session");
        jdbc.update("UPDATE access_state SET pin_hash=NULL, credential_version=0, failures=0, window_started_at=NULL, blocked_until=NULL WHERE id=1");
    }

    @Test
    void databaseHasOnlyFoundationAndNoDefaultPin() throws Exception {
        assertThat(jdbc.queryForObject("SELECT current_user", String.class)).isEqualTo("segredinhos_app");
        assertThat(jdbc.queryForObject("SELECT rolsuper OR rolcreatedb OR rolcreaterole OR rolbypassrls FROM pg_roles WHERE rolname=current_user", Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT has_table_privilege(current_user, 'flyway_schema_history', 'UPDATE')", Boolean.class)).isFalse();
        assertThat(jdbc.queryForObject("SELECT pin_hash FROM access_state WHERE id=1", String.class)).isNull();
        assertThat(jdbc.queryForList("SELECT tablename FROM pg_tables WHERE schemaname='public'", String.class))
            .containsExactlyInAnyOrder("access_state", "spring_session", "spring_session_attributes", "flyway_schema_history");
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
    }

    static class AdjustableClock extends Clock {
        final AtomicReference<Instant> now = new AtomicReference<>(Instant.now());
        void advance(Duration duration) { now.updateAndGet(instant -> instant.plus(duration)); }
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now.get(); }
    }
}
