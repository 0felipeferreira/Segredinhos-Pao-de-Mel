import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Properties;

/** Apenas provisionamento de desenvolvimento local, sem PIN nem dados de negócio. */
class DatabaseSetup {
    public static void main(String[] args) throws Exception {
        Path local = Path.of(args[0]).resolve(".local");
        String adminPassword = Files.readString(local.resolve("postgres-admin.pw")).strip();
        String migratorPassword = password();
        String appPassword = password();
        String baseUrl = "jdbc:postgresql://127.0.0.1:55432/";
        try {
            try (var connection = DriverManager.getConnection(baseUrl + "postgres", "segredinhos_local_admin", adminPassword)) {
                createRole(connection, "segredinhos_migrator", migratorPassword);
                createRole(connection, "segredinhos_app", appPassword);
                try (var statement = connection.createStatement()) {
                    try (var exists = statement.executeQuery("SELECT 1 FROM pg_database WHERE datname='segredinhos'")) {
                        if (!exists.next()) {
                            try (var create = connection.createStatement()) { create.execute("CREATE DATABASE segredinhos OWNER segredinhos_migrator"); }
                        }
                    }
                    statement.execute("REVOKE ALL ON DATABASE segredinhos FROM PUBLIC");
                    statement.execute("GRANT CONNECT ON DATABASE segredinhos TO segredinhos_app");
                    statement.execute("ALTER DATABASE segredinhos SET timezone='America/Araguaina'");
                }
            }
            try (var connection = DriverManager.getConnection(baseUrl + "segredinhos", "segredinhos_local_admin", adminPassword);
                    var statement = connection.createStatement()) {
                statement.execute("REVOKE ALL ON SCHEMA public FROM PUBLIC");
                statement.execute("GRANT USAGE, CREATE ON SCHEMA public TO segredinhos_migrator");
                statement.execute("GRANT USAGE ON SCHEMA public TO segredinhos_app");
                statement.execute("ALTER DEFAULT PRIVILEGES FOR ROLE segredinhos_migrator IN SCHEMA public REVOKE ALL ON TABLES FROM PUBLIC");
            }
            var properties = new Properties();
            properties.setProperty("spring.datasource.url", baseUrl + "segredinhos");
            properties.setProperty("spring.datasource.username", "segredinhos_app");
            properties.setProperty("spring.datasource.password", appPassword);
            properties.setProperty("spring.flyway.user", "segredinhos_migrator");
            properties.setProperty("spring.flyway.password", migratorPassword);
            try (var writer = Files.newBufferedWriter(local.resolve("database.properties"))) {
                properties.store(writer, "Somente desenvolvimento local. Nao compartilhar ou versionar.");
            }
            System.out.println("Banco local e papeis preparados; configuracao privada em .local/.");
        } catch (SQLException error) {
            // Não imprimir exceção SQL que possa conter o comando de criação de credenciais.
            System.err.println("Falha ao preparar banco local. SQLState: " + error.getSQLState());
            System.exit(1);
        }
    }

    private static void createRole(Connection connection, String name, String password) throws SQLException {
        // Identificador vem apenas das constantes acima; segredo é escapado pelo próprio PostgreSQL.
        try (var exists = connection.prepareStatement("SELECT 1 FROM pg_roles WHERE rolname=?")) {
            exists.setString(1, name);
            try (var result = exists.executeQuery()) {
                if (result.next()) throw new SQLException("Papel existente sem configuracao local; requer revisao administrativa.", "55000");
            }
        }
        try (var format = connection.prepareStatement("SELECT format('CREATE ROLE %I LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS PASSWORD %L', ?, ?)")) {
            format.setString(1, name); format.setString(2, password);
            try (var result = format.executeQuery(); var statement = connection.createStatement()) {
                result.next(); statement.execute(result.getString(1));
            }
        }
    }

    private static String password() {
        byte[] bytes = new byte[32]; new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
