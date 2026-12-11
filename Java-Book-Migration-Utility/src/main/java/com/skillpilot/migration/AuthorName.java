package com.skillpilot.migration;

public record AuthorName(String firstName, String lastName) {
    public static AuthorName from(String fullName) {
        if (fullName == null || fullName.isBlank()) return new AuthorName("", "");
        String normalized = fullName.trim().replaceAll("\\s+", " ");
        int separator = normalized.indexOf(' ');
        if (separator < 0) return new AuthorName(normalized, "");
        return new AuthorName(normalized.substring(0, separator),
                              normalized.substring(separator + 1));
    }
}
