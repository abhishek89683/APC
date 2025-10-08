package com.example.library.controller;
import com.example.library.model.Book;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;
    public BookController(BookService bookService) { this.bookService = bookService; }
    @GetMapping public List<Book> getAllBooks() { return bookService.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<Book> getBookById(@PathVariable Long id) { return ResponseEntity.ok(bookService.getById(id)); }
    @PostMapping public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
        Book created = bookService.create(book); return new ResponseEntity<>(created, HttpStatus.CREATED); }
    @PutMapping("/{id}") public ResponseEntity<Book> updateBook(@PathVariable Long id, @Valid @RequestBody Book book) {
        Book updated = bookService.update(id, book); return ResponseEntity.ok(updated); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.delete(id); return ResponseEntity.noContent().build(); }
}
