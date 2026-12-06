package com.library.service;

import com.library.dto.BookDto;
import com.library.repository.HibernateLibraryRepository;
import com.library.repository.LibraryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookCatalogJourneyTest {
    @TempDir
    Path temporaryDirectory;

    private LibraryRepository repository;
    private LibraryService library;
    private String bookId;

    @BeforeEach
    void setUp() throws SQLException {
        repository = new HibernateLibraryRepository(temporaryDirectory.resolve("library.db"));
        library = new LibraryService(repository);
        bookId = "B-" + UUID.randomUUID();
    }

    @AfterEach
    void tearDown() {
        repository.close();
    }

    @Test
    void bookCanBeCreatedReadUpdatedAndDeleted() throws SQLException {
        library.saveBook(new BookDto(bookId, "QA Foundations", "Test Author", "Testing",
                2024, 3, 0), false);

        assertEquals("QA Foundations", library.books().get(0).title());

        library.saveBook(new BookDto(bookId, "QA Foundations Revised", "Test Author", "Testing",
                2025, 4, 0), true);

        assertEquals("QA Foundations Revised", library.books().get(0).title());
        assertEquals(4, library.books().get(0).availableQuantity());

        library.deleteBook(bookId);
        assertFalse(library.books().stream().anyMatch(book -> book.bookId().equals(bookId)));
    }

    @Test
    void invalidBookDataIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> library.saveBook(
                new BookDto("", " ", " ", " ", 2024, 0, 0), false));
    }
}
