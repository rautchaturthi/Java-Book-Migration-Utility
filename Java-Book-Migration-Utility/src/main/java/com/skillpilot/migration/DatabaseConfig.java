package com.skillpilot.migration;

public record DatabaseConfig(String url, String username, String password) {
    public static DatabaseConfig source() {
        return fromEnvironment("SOURCE_DB", "jdbc:mysql://localhost:3306/legacy_library");
    }
    public static DatabaseConfig target() {
        return fromEnvironment("TARGET_DB", "jdbc:mysql://localhost:3306/new_library");
    }
    private static DatabaseConfig fromEnvironment(String prefix, String defaultUrl) {
        return new DatabaseConfig(env(prefix + "_URL", defaultUrl),
                                  env(prefix + "_USER", "root"),
                                  env(prefix + "_PASSWORD", ""));
    }
    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }
}
