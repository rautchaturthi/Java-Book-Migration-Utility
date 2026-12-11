package com.skillpilot.migration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnectionFactory {
    private DatabaseConnectionFactory() {}
    public static Connection open(DatabaseConfig config) throws SQLException {
        return DriverManager.getConnection(config.url(), config.username(), config.password());
    }
}
