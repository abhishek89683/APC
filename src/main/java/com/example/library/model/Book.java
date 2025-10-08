package com.example.library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "books", uniqueConstraints = {@UniqueConstraint(columnNames = {"isbn"})})
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String title;

    private String author;

    @NotBlank
    private String isbn;

    private Integer publishedYear;

    @Column(nullable = false)
    private boolean available = true;

    @Column(nullable = false)
    private Integer quantity = 1;

    public Book() {}

    // Constructor without quantity (default quantity = 1)
    public Book(String title, String author, String isbn, Integer publishedYear) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.quantity = 1;
        this.available = true;
    }

    // ✅ Constructor with quantity
    public Book(String title, String author, String isbn, Integer publishedYear, Integer quantity) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.quantity = quantity != null && quantity > 0 ? quantity : 1;
        this.available = this.quantity > 0;
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Integer getPublishedYear() { return publishedYear; }
    public void setPublishedYear(Integer publishedYear) { this.publishedYear = publishedYear; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        this.available = quantity > 0; // update availability whenever quantity changes
    }
}
