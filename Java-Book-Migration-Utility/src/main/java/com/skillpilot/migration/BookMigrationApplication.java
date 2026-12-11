package com.skillpilot.migration;

import java.sql.Connection;

public class BookMigrationApplication {
    public static void main(String[] args) {
        try (Connection source = DatabaseConnectionFactory.open(DatabaseConfig.source());
             Connection target = DatabaseConnectionFactory.open(DatabaseConfig.target())) {
            System.out.println("Connected to source and target databases.");
            int count = new BookMigrationService().migrate(source, target);
            System.out.println("Final transferred row count: " + count);
        } catch (Exception exception) {
            System.err.println("Migration failed: " + exception.getMessage());
            exception.printStackTrace();
            System.exit(1);
        }
    }
}
