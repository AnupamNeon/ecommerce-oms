package com.ecommerce.util;

import com.ecommerce.config.ApplicationProperties;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Wrapper around HikariCP providing pooled connections.
 * Initialized once on first access; closed on JVM shutdown.
 */
public final class DBConnectionPool {

    private static volatile HikariDataSource dataSource;

    private DBConnectionPool() { /* prevent instantiation */ }

    /**
     * Returns a pooled connection from HikariCP.
     */
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    /**
     * Gracefully closes the pool. Call on application shutdown.
     */
    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            dataSource = null;
            System.out.println("[DBConnectionPool] HikariCP pool closed.");
        }
    }

    private static HikariDataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DBConnectionPool.class) {
                if (dataSource == null) {
                    ApplicationProperties props = ApplicationProperties.getInstance();

                    HikariConfig cfg = new HikariConfig();
                    cfg.setJdbcUrl(props.get("db.url"));
                    cfg.setUsername(props.get("db.username"));
                    cfg.setPassword(props.get("db.password"));
                    cfg.setMaximumPoolSize(props.getInt("db.pool.maximumPoolSize", 10));
                    cfg.setMinimumIdle(props.getInt("db.pool.minimumIdle", 2));
                    cfg.setConnectionTimeout(props.getLong("db.pool.connectionTimeout", 30000));
                    cfg.setIdleTimeout(props.getLong("db.pool.idleTimeout", 600000));
                    cfg.setMaxLifetime(props.getLong("db.pool.maxLifetime", 1800000));

                    // MySQL-specific optimizations
                    cfg.addDataSourceProperty("cachePrepStmts", "true");
                    cfg.addDataSourceProperty("prepStmtCacheSize", "250");
                    cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
                    cfg.addDataSourceProperty("useServerPrepStmts", "true");

                    dataSource = new HikariDataSource(cfg);
                    System.out.println("[DBConnectionPool] HikariCP pool initialized.");

                    // Register shutdown hook
                    Runtime.getRuntime().addShutdownHook(new Thread(DBConnectionPool::shutdown));
                }
            }
        }
        return dataSource;
    }
}