package com.skillpilot.migration;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthorNameTest {
    @Test void splitsFirstAndLastName() {
        assertEquals(new AuthorName("Jane", "Austen"), AuthorName.from("Jane Austen"));
    }
    @Test void preservesRemainingNameParts() {
        assertEquals(new AuthorName("Mary", "Ann Evans"), AuthorName.from("Mary Ann Evans"));
    }
    @Test void handlesSingleName() {
        assertEquals(new AuthorName("Plato", ""), AuthorName.from("Plato"));
    }
    @Test void handlesNullAndBlank() {
        assertEquals(new AuthorName("", ""), AuthorName.from(null));
        assertEquals(new AuthorName("", ""), AuthorName.from("  "));
    }
}
