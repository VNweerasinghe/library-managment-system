package com.library.service;

import com.library.dto.BookDto;
import com.library.dto.LoanDto;
import com.library.dto.MemberDto;
import com.library.repository.HibernateLibraryRepository;
import com.library.repository.LibraryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanLifecycleJourneyTest {
    @TempDir
    Path temporaryDirectory;

    private LibraryRepository repository;
    private LibraryService library;
    private String bookId;
    private String memberId;

    @BeforeEach
    void setUp() throws SQLException {
        repository = new HibernateLibraryRepository(temporaryDirectory.resolve("library.db"));
        library = new LibraryService(repository);
        bookId = "B-" + UUID.randomUUID();
        memberId = "M-" + UUID.randomUUID();
        library.saveBook(new BookDto(bookId, "Journey Book", "QA Author", "Testing",
                2024, 1, 0), false);
        library.saveMember(new MemberDto(memberId, "Journey Reader", "journey@example.com",
                "0772222222", "Journey Street"), false);
    }

    @AfterEach
    void tearDown() {
        repository.close();
    }

    @Test
    void bookCanBeIssuedTrackedReturnedAndAvailabilityRestored() throws SQLException {
        LocalDate issuedOn = LocalDate.now();

        library.issueBook(memberId, bookId, issuedOn, issuedOn.plusDays(14));

        assertEquals(0, library.books().get(0).availableQuantity());
        assertEquals(1, library.activeLoans().size());

        LoanDto activeLoan = library.activeLoans().get(0);
        library.returnBook(activeLoan.loanId(), issuedOn);

        assertEquals(1, library.books().get(0).availableQuantity());
        assertEquals(0, library.activeLoans().size());
        assertEquals("Returned", library.loans().get(0).status());
    }

    @Test
    void unavailableBookCannotBeIssuedTwice() throws SQLException {
        LocalDate today = LocalDate.now();
        library.issueBook(memberId, bookId, today, today.plusDays(14));

        assertThrows(IllegalArgumentException.class, () ->
                library.issueBook(memberId, bookId, today, today.plusDays(14)));
    }
}
