package com.example.library.service;

import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // ✅ Create book (or increment quantity if ISBN exists)
    @Override
    public Book create(Book book) {
        return bookRepository.findByIsbn(book.getIsbn())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + 1);
                    existing.setAvailable(true); // ensure marked available
                    return bookRepository.save(existing);
                })
                .orElseGet(() -> {
                    book.setQuantity(1);
                    book.setAvailable(true);
                    return bookRepository.save(book);
                });
    }

    // ✅ Update book details (except quantity here)
    @Override
    public Book update(Long id, Book book) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));

        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setIsbn(book.getIsbn());
        existing.setPublishedYear(book.getPublishedYear());
        // do not overwrite quantity unless you add a setter option
        return bookRepository.save(existing);
    }

    // ✅ Get book by ID
    @Override
    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
    }

    // ✅ Get all books
    @Override
    public List<Book> getAll() {
        return bookRepository.findAll();
    }

    // ✅ Delete book
    @Override
    public void delete(Long id) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        bookRepository.delete(existing);
    }

    // ✅ Issue book (decrease quantity)
    @Override
    public Book issueBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));

        if (book.getQuantity() <= 0) {
            throw new RuntimeException("Book not available!");
        }

        book.setQuantity(book.getQuantity() - 1);
        if (book.getQuantity() == 0) {
            book.setAvailable(false);
        }
        return bookRepository.save(book);
    }

    // ✅ Return book (increase quantity)
    @Override
    public Book returnBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));

        book.setQuantity(book.getQuantity() + 1);
        book.setAvailable(true);
        return bookRepository.save(book);
    }
}
