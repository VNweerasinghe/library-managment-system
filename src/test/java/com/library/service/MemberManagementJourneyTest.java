package com.library.service;

import com.library.dto.MemberDto;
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

class MemberManagementJourneyTest {
    @TempDir
    Path temporaryDirectory;

    private LibraryRepository repository;
    private LibraryService library;
    private String memberId;

    @BeforeEach
    void setUp() throws SQLException {
        repository = new HibernateLibraryRepository(temporaryDirectory.resolve("library.db"));
        library = new LibraryService(repository);
        memberId = "M-" + UUID.randomUUID();
    }

    @AfterEach
    void tearDown() {
        repository.close();
    }

    @Test
    void memberCanBeRegisteredReadUpdatedAndDeleted() throws SQLException {
        library.saveMember(new MemberDto(memberId, "QA Reader", "qa.reader@example.com",
                "0770000000", "Test Street"), false);

        assertEquals("QA Reader", library.members().get(0).fullName());

        library.saveMember(new MemberDto(memberId, "QA Reader Updated", "qa.updated@example.com",
                "0771111111", "Updated Street"), true);

        assertEquals("QA Reader Updated", library.members().get(0).fullName());

        library.deleteMember(memberId);
        assertFalse(library.members().stream().anyMatch(member -> member.memberId().equals(memberId)));
    }

    @Test
    void invalidEmailIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> library.saveMember(
                new MemberDto(memberId, "QA Reader", "not-an-email",
                        "0770000000", "Test Street"), false));
    }
}
