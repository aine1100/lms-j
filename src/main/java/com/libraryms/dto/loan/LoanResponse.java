package com.libraryms.dto.loan;

import com.libraryms.enums.LoanStatus;
import com.libraryms.models.Loan;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Book loan record")
public record LoanResponse(
        @Schema(description = "Loan ID", example = "1")
        Long id,
        @Schema(description = "Borrowed book ID", example = "1")
        Long bookId,
        @Schema(description = "Borrowed book title", example = "The Great Gatsby")
        String bookTitle,
        @Schema(description = "Borrower email", example = "student@libraryms.local")
        String borrowerEmail,
        @Schema(description = "Borrow date")
        LocalDate borrowedAt,
        @Schema(description = "Due date")
        LocalDate dueAt,
        @Schema(description = "Return date, if returned")
        LocalDate returnedAt,
        @Schema(description = "When the due-soon reminder email was sent")
        Instant dueReminderSentAt,
        @Schema(description = "Loan status", example = "ACTIVE")
        LoanStatus status
) {
    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getBorrower().getEmail(),
                loan.getBorrowedAt(),
                loan.getDueAt(),
                loan.getReturnedAt(),
                loan.getDueReminderSentAt(),
                loan.getStatus()
        );
    }
}
