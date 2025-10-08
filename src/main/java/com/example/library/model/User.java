package com.example.library.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String role; // "USER" or "LIBRARIAN"

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Issue> issuedBooks = new ArrayList<>();

    public User() {}

    public User(String username, String role) {
        this.username = username;
        this.role = role;
    }

    // --- Getters & Setters ---
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }

    public List<Issue> getIssuedBooks() {
        return issuedBooks;
    }
    public void setIssuedBooks(List<Issue> issuedBooks) {
        this.issuedBooks = issuedBooks;
    }

    // --- Utility methods for convenience ---
    public void addIssuedBook(Issue issue) {
        issuedBooks.add(issue);
        issue.setUser(this);
    }

    public void removeIssuedBook(Issue issue) {
        issuedBooks.remove(issue);
        issue.setUser(null);
    }
}
