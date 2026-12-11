package com.skillpilot.migration;

public record Book(long id, String title, String authorFirstName,
                   String authorLastName, Integer publishedYear, String isbn) {}
