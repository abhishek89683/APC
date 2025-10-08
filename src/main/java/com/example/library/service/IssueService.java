package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Issue;
import com.example.library.model.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.IssueRepository;
import com.example.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class IssueService {

    private final IssueRepository issueRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public IssueService(IssueRepository issueRepository, BookRepository bookRepository, UserRepository userRepository) {
        this.issueRepository = issueRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public String issueBook(Long bookId, Long userId) {
        Book book = bookRepository.findById(bookId).orElseThrow(() -> new RuntimeException("Book not found"));
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        if (book.getQuantity() <= 0) return "Book not available";

        Issue issue = new Issue(book, user, LocalDate.now(), LocalDate.now().plusDays(14));
        issueRepository.save(issue);

        book.setQuantity(book.getQuantity() - 1);
        bookRepository.save(book);

        return "Book issued to " + user.getUsername();
    }

    public String returnBook(Long issueId) {
        Issue issue = issueRepository.findById(issueId).orElseThrow(() -> new RuntimeException("Issue record not found"));
        Book book = issue.getBook();
        book.setQuantity(book.getQuantity() + 1);
        bookRepository.save(book);

        issue.setReturnDate(LocalDate.now());
        issueRepository.save(issue);

        return "Book returned successfully: " + book.getTitle();
    }

    public List<Issue> getAllIssuedBooks() {
        return issueRepository.findAll();
    }
}
