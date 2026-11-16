package br.com.segredinhos;

import br.com.segredinhos.purchases.PurchaseController.*;
import br.com.segredinhos.purchases.PurchaseRepository;
import br.com.segredinhos.purchases.PurchaseService;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.assertj.core.api.Assertions.assertThat;

class PurchaseLifecycleTest {
    @Test
    void migrationFromPhase2AndTwoApplicationStartsPreserveDataAndOperations() throws Exception {
        // Todo o ciclo usa um cluster descartável separado, com fixtures explicitamente sintéticas.
        try(var pg=EmbeddedPostgres.builder().setPort(0)
                .setOverrideWorkingDirectory(new File("../.cache/embedded-pg"))
                .setDataDirectory(new File("../.cache/tmp/lifecycle-"+UUID.randomUUID())).start()) {
            try(var c=pg.getPostgresDatabase().getConnection();var s=c.createStatement()) {
                s.execute("CREATE ROLE segredinhos_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS");
            }
            String admin=pg.getJdbcUrl("postgres","postgres");
            Flyway.configure().dataSource(admin,"postgres","").target("2").load().migrate();
            UUID market=UUID.randomUUID(),ingredient=UUID.randomUUID(),pack=UUID.randomUUID();
            try(var c=pg.getPostgresDatabase().getConnection();var s=c.createStatement()) {
                s.execute("UPDATE access_state SET pin_hash='fixture-hash-only-in-disposable-database',credential_version=42");
                s.execute("INSERT INTO markets(id,name,branch) VALUES ('"+market+"','Mercado fixture','Filial fixture')");
                s.execute("INSERT INTO ingredients(id,name,brand,base_unit) VALUES ('"+ingredient+"','Ingrediente fixture','Marca fixture','g')");
                s.execute("INSERT INTO ingredient_packages(id,ingredient_id,description,content,unit) VALUES ('"+pack+"','"+ingredient+"','Pacote fixture',2,'kg')");
                s.execute("INSERT INTO spring_session(primary_id,session_id,creation_time,last_access_time,max_inactive_interval,expiry_time,principal_name) VALUES ('"+UUID.randomUUID()+"','"+UUID.randomUUID()+"',"+System.currentTimeMillis()+","+System.currentTimeMillis()+",1800,"+(System.currentTimeMillis()+1800000)+",'Fixture')");
            }
            var day=LocalDate.now(ZoneId.of("America/Araguaina"));
            UUID draft=UUID.randomUUID(),confirmed=UUID.randomUUID(),createKey=UUID.randomUUID(),confirmKey=UUID.randomUUID();
            var confirmedBody=new Draft(confirmed,market,day);
            try(var app=start(pg)) {
                var jdbc=app.getBean(JdbcTemplate.class);
                assertThat(jdbc.queryForObject("SELECT credential_version FROM access_state",Long.class)).isEqualTo(42);
                assertThat(jdbc.queryForObject("SELECT pin_hash FROM access_state",String.class)).isEqualTo("fixture-hash-only-in-disposable-database");
                assertThat(jdbc.queryForObject("SELECT count(*) FROM spring_session WHERE principal_name='Fixture'",Integer.class)).isEqualTo(1);
                assertThat(jdbc.queryForObject("SELECT count(*) FROM ingredients WHERE id=?",Integer.class,ingredient)).isEqualTo(1);
                assertThat(jdbc.queryForObject("SELECT count(*) FROM purchases",Integer.class)).isZero();
                var service=app.getBean(PurchaseService.class);
                service.create(UUID.randomUUID(),new Draft(draft,market,day));
                service.item(UUID.randomUUID(),draft,UUID.randomUUID(),new Item(ingredient,pack,BigDecimal.ONE,new BigDecimal("2.35"),day.plusDays(20),0));
                service.create(createKey,confirmedBody);
                service.item(UUID.randomUUID(),confirmed,UUID.randomUUID(),new Item(ingredient,pack,new BigDecimal("3"),new BigDecimal("2.35"),day.plusDays(20),0));
                service.confirm(confirmKey,confirmed,new Revision(1));
            }
            // Uma nova instância Spring, com novas conexões e serviços, lê o mesmo PostgreSQL.
            try(var app=start(pg)) {
                var repo=app.getBean(PurchaseRepository.class);var jdbc=app.getBean(JdbcTemplate.class);
                assertThat(repo.detail(draft).get("status")).isEqualTo("DRAFT");
                assertThat(repo.items(draft)).hasSize(1);
                assertThat(repo.detail(confirmed).get("status")).isEqualTo("CONFIRMED");
                assertThat(repo.detail(confirmed).get("total")).isEqualTo("7.05");
                app.getBean(PurchaseService.class).create(createKey,confirmedBody);
                app.getBean(PurchaseService.class).confirm(confirmKey,confirmed,new Revision(1));
                assertThat(jdbc.queryForObject("SELECT count(*) FROM stock_lots",Integer.class)).isEqualTo(1);
                assertThat(jdbc.queryForObject("SELECT sum(quantity) FROM stock_movements",BigDecimal.class)).isEqualByComparingTo("6000");
                assertThat(jdbc.queryForObject("SELECT has_table_privilege(current_user,'stock_movements','UPDATE')",Boolean.class)).isFalse();
                assertThat(jdbc.queryForObject("SELECT has_table_privilege(current_user,'stock_movements','DELETE')",Boolean.class)).isFalse();
            }
        }
    }
    private ConfigurableApplicationContext start(EmbeddedPostgres pg) {
        return new SpringApplicationBuilder(SegredinhosApplication.class).run(
            "--spring.config.import=", "--server.port=0", "--server.address=127.0.0.1", "--debug=false",
            "--spring.datasource.url="+pg.getJdbcUrl("segredinhos_app","postgres"),
            "--spring.datasource.username=segredinhos_app", "--spring.datasource.password=",
            "--spring.flyway.url="+pg.getJdbcUrl("postgres","postgres"),
            "--spring.flyway.user=postgres", "--spring.flyway.password=");
    }
}
