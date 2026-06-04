package com.libraryms.repository;

import com.libraryms.models.LibraryUser;
import com.libraryms.models.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    @EntityGraph(attributePaths = {"book", "borrower"})
    Page<Loan> findByBorrowerOrderByBorrowedAtDesc(LibraryUser borrower, Pageable pageable);

    @EntityGraph(attributePaths = {"book", "borrower"})
    Page<Loan> findAllByOrderByBorrowedAtDesc(Pageable pageable);
}
