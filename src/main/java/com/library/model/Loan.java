package com.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_id")
    private Long loanId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    protected Loan() {
    }

    public Loan(Member member, Book book, LocalDate issueDate, LocalDate dueDate) {
        this.member = member;
        this.book = book;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public long loanId() { return loanId == null ? 0L : loanId; }
    public String memberId() { return member.memberId(); }
    public String memberName() { return member.fullName(); }
    public String bookId() { return book.bookId(); }
    public String bookTitle() { return book.title(); }
    public LocalDate issueDate() { return issueDate; }
    public LocalDate dueDate() { return dueDate; }
    public LocalDate returnDate() { return returnDate; }

    public void markReturned(LocalDate date) {
        this.returnDate = date;
    }

    public Member member() { return member; }
    public Book book() { return book; }

    public String status() {
        if (returnDate != null) {
            return "Returned";
        }
        return dueDate.isBefore(LocalDate.now()) ? "Overdue" : "Borrowed";
    }

    @Override
    public String toString() {
        return bookTitle() + " / " + memberName() + " (due " + dueDate + ")";
    }
}
