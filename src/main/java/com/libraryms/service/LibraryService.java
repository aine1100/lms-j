package com.libraryms.service;

import com.libraryms.enums.LoanStatus;
import com.libraryms.enums.Role;
import com.libraryms.exceptions.NotFoundException;
import com.libraryms.models.Book;
import com.libraryms.models.LibraryUser;
import com.libraryms.models.Loan;
import com.libraryms.repository.BookRepository;
import com.libraryms.repository.LoanRepository;
import com.libraryms.repository.UserRepository;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LibraryService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public LibraryService(BookRepository bookRepository,
                          LoanRepository loanRepository,
                          UserRepository userRepository,
                          EmailService emailService) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public Page<Book> findAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    public Book findBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book not found: " + id));
    }

    public Book createBook(Book book) {
        validateCopies(book);
        return bookRepository.save(book);
    }

    public Book updateBook(Long id, Book updated) {
        validateCopies(updated);
        Book book = findBook(id);
        book.setIsbn(updated.getIsbn());
        book.setTitle(updated.getTitle());
        book.setAuthor(updated.getAuthor());
        book.setTotalCopies(updated.getTotalCopies());
        book.setAvailableCopies(updated.getAvailableCopies());
        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        Book book = findBook(id);
        bookRepository.delete(book);
    }

    public Loan borrowBook(Long bookId, LibraryUser borrower) {
        if (borrower.getRole() != Role.STUDENT) {
            throw new IllegalStateException("Only students can borrow books");
        }

        Book book = findBook(bookId);
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies for book " + book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Loan loan = new Loan(book, borrower, LocalDate.now(), LocalDate.now().plusWeeks(2), LoanStatus.BORROWED);
        Loan savedLoan = loanRepository.save(loan);
        bookRepository.save(book);
        emailService.sendBorrowConfirmation(borrower, savedLoan);
        return savedLoan;
    }

    public Loan returnLoan(Long loanId, LibraryUser actor) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new NotFoundException("Loan not found: " + loanId));

        if (!loan.getBorrower().getId().equals(actor.getId()) && actor.getRole() != Role.LIBRARIAN) {
            throw new IllegalStateException("You are not allowed to return this loan");
        }
        if (loan.getStatus() == LoanStatus.RETURNED) {
            return loan;
        }

        loan.markReturned(LocalDate.now());
        loan.getBook().setAvailableCopies(loan.getBook().getAvailableCopies() + 1);
        bookRepository.save(loan.getBook());
        return loanRepository.save(loan);
    }

    public Page<Loan> loansForCurrentUser(LibraryUser user, Pageable pageable) {
        return loanRepository.findByBorrowerOrderByBorrowedAtDesc(user, pageable);
    }

    public Page<Loan> allLoans(Pageable pageable) {
        return loanRepository.findAllByOrderByBorrowedAtDesc(pageable);
    }

    public LibraryUser currentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Authenticated user not found"));
    }

    private void validateCopies(Book book) {
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            throw new IllegalStateException("Available copies cannot exceed total copies");
        }
    }
}
