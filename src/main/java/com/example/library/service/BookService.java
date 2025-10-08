package com.example.library.service;

import com.example.library.model.Book;
import java.util.List;

public interface BookService {

    Book create(Book book);
    Book update(Long id, Book book);
    Book getById(Long id);
    List<Book> getAll();
    void delete(Long id);

    // user actions
    Book issueBook(Long id);
    Book returnBook(Long id);
}
