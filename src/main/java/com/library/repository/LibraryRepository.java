package com.library.repository;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface LibraryRepository extends AutoCloseable {
    List<Book> findBooks() throws SQLException;

    void createBook(Book book) throws SQLException;

    void updateBook(Book book) throws SQLException;

    void deleteBook(String bookId) throws SQLException;

    List<Member> findMembers() throws SQLException;

    void createMember(Member member) throws SQLException;

    void updateMember(Member member) throws SQLException;

    void deleteMember(String memberId) throws SQLException;

    List<Loan> findLoans() throws SQLException;

    List<Loan> findActiveLoans() throws SQLException;

    void issueBook(String memberId, String bookId, LocalDate issueDate, LocalDate dueDate)
            throws SQLException;

    void returnBook(long loanId, LocalDate returnDate) throws SQLException;

    long countBooks() throws SQLException;

    long countMembers() throws SQLException;

    long countActiveLoans() throws SQLException;

    long countOverdueLoans() throws SQLException;

    @Override
    void close();
}
