package com.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @Column(name = "book_id")
    private String bookId;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private String category;

    @Column(name = "published_year", nullable = false)
    private int publishedYear;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    protected Book() {
    }

    public Book(String bookId, String title, String author, String category,
                int publishedYear, int quantity, int availableQuantity) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publishedYear = publishedYear;
        this.quantity = quantity;
        this.availableQuantity = availableQuantity;
    }

    public String bookId() { return bookId; }
    public String title() { return title; }
    public String author() { return author; }
    public String category() { return category; }
    public int publishedYear() { return publishedYear; }
    public int quantity() { return quantity; }
    public int availableQuantity() { return availableQuantity; }

    public void update(String title, String author, String category, int publishedYear, int quantity) {
        int onLoan = this.quantity - this.availableQuantity;
        if (quantity < onLoan) {
            throw new IllegalArgumentException("Quantity cannot be below the number currently on loan.");
        }
        this.title = title;
        this.author = author;
        this.category = category;
        this.publishedYear = publishedYear;
        this.quantity = quantity;
        this.availableQuantity = quantity - onLoan;
    }

    public void issueCopy() {
        if (availableQuantity < 1) {
            throw new IllegalArgumentException("The selected book is unavailable.");
        }
        availableQuantity--;
    }

    public void receiveCopy() {
        if (availableQuantity >= quantity) {
            throw new IllegalArgumentException("The book is already fully available.");
        }
        availableQuantity++;
    }

    @Override
    public String toString() {
        return bookId + " - " + title + " (" + availableQuantity + " available)";
    }
}
