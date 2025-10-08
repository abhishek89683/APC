package com.example.library.console;

import com.example.library.model.Book;
import com.example.library.model.Issue;
import com.example.library.model.Role;
import com.example.library.model.User;
import com.example.library.model.Student;   // ✅ Added Student DTO
import com.example.library.service.BookService;
import com.example.library.service.IssueService;
import com.example.library.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleApp implements CommandLineRunner {

    private final BookService bookService;
    private final IssueService issueService;
    private final UserService userService;
    private final RestTemplate restTemplate; // ✅ for calling Student-service

    public ConsoleApp(BookService bookService, IssueService issueService, UserService userService) {
        this.bookService = bookService;
        this.issueService = issueService;
        this.userService = userService;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Library Management System (Console) ===");

        System.out.print("Login as (1 = User, 2 = Librarian): ");
        int roleChoice = scanner.nextInt();
        scanner.nextLine(); // consume newline
        Role role = (roleChoice == 2) ? Role.LIBRARIAN : Role.USER;

        User currentUser = null;
        if (role == Role.USER) {
            System.out.print("Enter your username: ");
            String username = scanner.nextLine();

            // ✅ Create a RestTemplate to call student-service
            String url = "http://localhost:8081/api/students";
            Student[] students = restTemplate.getForObject(url, Student[].class);

            boolean exists = false;
            Student loggedStudent = null;

            if (students != null) {
                for (Student s : students) {
                    if (s.getName().equalsIgnoreCase(username)) {
                        exists = true;
                        loggedStudent = s;
                        break;
                    }
                }
            }

            if (exists) {
                System.out.println("✅ User already exists in Student DB (ID: " + loggedStudent.getId() +
                        ", Gmail: " + loggedStudent.getGmail() + "). Logging in...");
            } else {
                // If not exists, create new student in student-service
                Student newStudent = new Student(username, username.toLowerCase() + "@gmail.com");
                Student saved = restTemplate.postForObject(url, newStudent, Student.class);
                System.out.println("✅ New user created in Student DB (ID: " + saved.getId() +
                        ", Gmail: " + saved.getGmail() + "). Logging in...");
            }

            // ✅ Also maintain current user in Library DB
            currentUser = userService.findOrCreateUser(username, role);
        }

        while (true) {
            showMenu(role);
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            if (role == Role.USER) {
                switch (choice) {
                    case 1 -> viewAllBooks();
                    case 2 -> viewBookById(scanner);
                    case 3 -> issueBook(scanner, currentUser);
                    case 4 -> returnBook(scanner, currentUser);
                    case 5 -> viewAllIssuedBooks();
                    case 6 -> {
                        System.out.println("Exiting... Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            } else { // Librarian
                switch (choice) {
                    case 1 -> addBook(scanner);
                    case 2 -> viewAllBooks();
                    case 3 -> updateBook(scanner);
                    case 4 -> deleteBook(scanner);
                    case 5 -> viewAllIssuedBooks();
                    case 6 -> {
                        System.out.println("Exiting... Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            }
        }
    }

    private void showMenu(Role role) {
        System.out.println("\n=== Menu ===");
        if (role == Role.USER) {
            System.out.println("1. View All Books");
            System.out.println("2. View Book by ID");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. View All Issued Books");
            System.out.println("6. Exit");
        } else {
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. View All Issued Books");
            System.out.println("6. Exit");
        }
        System.out.print("Choose an option: ");
    }

    // --- Librarian Methods ---
    private void addBook(Scanner scanner) {
        System.out.print("Enter Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine();
        System.out.print("Enter ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Enter Published Year: ");
        int year = scanner.nextInt();
        System.out.print("Enter Quantity: ");
        int quantity = scanner.nextInt();
        scanner.nextLine();

        Book book = new Book(title, author, isbn, year, quantity);
        bookService.create(book);
        System.out.println("✅ Book added successfully (or quantity updated if ISBN exists)!");
    }

    private void updateBook(Scanner scanner) {
        System.out.print("Enter Book ID to update: ");
        Long id = scanner.nextLong();
        scanner.nextLine();

        System.out.print("Enter New Title: ");
        String newTitle = scanner.nextLine();
        System.out.print("Enter New Author: ");
        String newAuthor = scanner.nextLine();
        System.out.print("Enter New ISBN: ");
        String newIsbn = scanner.nextLine();
        System.out.print("Enter New Published Year: ");
        int newYear = scanner.nextInt();
        System.out.print("Enter New Quantity: ");
        int newQuantity = scanner.nextInt();
        scanner.nextLine();

        Book updatedBook = new Book(newTitle, newAuthor, newIsbn, newYear, newQuantity);
        bookService.update(id, updatedBook);
        System.out.println("✅ Book updated successfully!");
    }

    private void deleteBook(Scanner scanner) {
        System.out.print("Enter Book ID to delete: ");
        Long id = scanner.nextLong();
        scanner.nextLine();

        bookService.delete(id);
        System.out.println("✅ Book deleted successfully!");
    }

    // --- Common Methods ---
    private void viewAllBooks() {
        List<Book> books = bookService.getAll();
        if (books.isEmpty()) {
            System.out.println("No books found.");
        } else {
            System.out.println("ID | Title | Author | ISBN | Year | Quantity | Status");
            for (Book b : books) {
                System.out.println(
                        b.getId() + " | " +
                                b.getTitle() + " | " +
                                b.getAuthor() + " | " +
                                b.getIsbn() + " | " +
                                b.getPublishedYear() + " | " +
                                b.getQuantity() + " | " +
                                (b.getQuantity() > 0 ? "Available" : "Issued Out")
                );
            }
        }
    }

    private void viewBookById(Scanner scanner) {
        System.out.print("Enter Book ID: ");
        Long id = scanner.nextLong();
        scanner.nextLine();

        try {
            Book book = bookService.getById(id);
            System.out.println(
                    book.getId() + " | " +
                            book.getTitle() + " | " +
                            book.getAuthor() + " | " +
                            book.getIsbn() + " | " +
                            book.getPublishedYear() + " | " +
                            book.getQuantity() + " | " +
                            (book.getQuantity() > 0 ? "Available" : "Issued Out")
            );
        } catch (Exception e) {
            System.out.println("❌ Book not found!");
        }
    }

    // --- User Methods ---
    private void issueBook(Scanner scanner, User user) {
        System.out.print("Enter Book ID to issue: ");
        Long id = scanner.nextLong();
        scanner.nextLine();

        try {
            String message = issueService.issueBook(id, user.getId());
            System.out.println("✅ " + message);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void returnBook(Scanner scanner, User user) {
        System.out.print("Enter Issue ID to return: ");
        Long issueId = scanner.nextLong();
        scanner.nextLine();

        try {
            String message = issueService.returnBook(issueId);
            System.out.println("✅ " + message);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void viewAllIssuedBooks() {
        List<Issue> issues = issueService.getAllIssuedBooks();
        if (issues.isEmpty()) {
            System.out.println("No books are issued.");
        } else {
            System.out.println("Book | User | Issue Date | Due Date | Return Date");
            for (Issue i : issues) {
                System.out.println(
                        i.getBook().getTitle() + " | " +
                                i.getUser().getUsername() + " | " +
                                i.getIssueDate() + " | " +
                                i.getDueDate() + " | " +
                                (i.getReturnDate() != null ? i.getReturnDate() : "Not returned")
                );
            }
        }
    }
}
