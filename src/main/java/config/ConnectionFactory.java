package config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionFactory {
    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();
        
        String host = getEnv("AZURE_PGHOST", "puc.postgres.database.azure.com");
        String port = getEnv("AZURE_PGPORT", "5432");
        String db   = getEnv("AZURE_PGDB", "projeto");
        String user = getEnv("AZURE_PGUSER", "adm");
        String pass = getEnv("AZURE_PGPASSWORD", "Costatulio!");
        boolean ssl = Boolean.parseBoolean(getEnv("AZURE_PGSSL", "true"));
        String sslMode = ssl ? "require" : "disable";

        String url = String.format(
                "jdbc:postgresql://%s:%s/%s?sslmode=%s",
                host, port, db, sslMode
        );

        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(pass);
        
        // Connection pool settings for optimal performance
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setConnectionTestQuery("SELECT 1");
        
        dataSource = new HikariDataSource(config);
        
        // Connection pool initialized
    }

    private static String getEnv(String key, String def) {
        String v = System.getenv(key);
        return (v != null && !v.isBlank()) ? v : def;
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
    
    public static void close() {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}

