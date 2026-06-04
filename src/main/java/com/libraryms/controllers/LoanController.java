package com.libraryms.controllers;

import com.libraryms.config.OpenApiResponses;
import com.libraryms.dto.common.PageResponse;
import com.libraryms.dto.loan.LoanResponse;
import com.libraryms.service.LibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.security.Principal;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Loans")
@SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
public class LoanController {

    private final LibraryService libraryService;

    public LoanController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @Operation(
            summary = "Borrow a book",
            description = "Creates a loan for the authenticated student and sends a borrow confirmation email."
    )
    @ApiResponse(responseCode = "200", description = "Book borrowed",
            content = @Content(schema = @Schema(implementation = LoanResponse.class)))
    @OpenApiResponses.StandardProtected
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/student/books/{bookId}/borrow")
    public LoanResponse borrowBook(
            @Parameter(description = "Book ID to borrow", example = "1") @PathVariable Long bookId,
            Principal principal) {
        return LoanResponse.from(libraryService.borrowBook(bookId, libraryService.currentUser(principal.getName())));
    }

    @Operation(summary = "Return a borrowed book", description = "Marks the loan as returned for the authenticated student.")
    @ApiResponse(responseCode = "200", description = "Book returned",
            content = @Content(schema = @Schema(implementation = LoanResponse.class)))
    @OpenApiResponses.StandardProtected
    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/student/loans/{loanId}/return")
    public LoanResponse returnLoan(
            @Parameter(description = "Loan ID to return", example = "1") @PathVariable Long loanId,
            Principal principal) {
        return LoanResponse.from(libraryService.returnLoan(loanId, libraryService.currentUser(principal.getName())));
    }

    @Operation(
            summary = "List my loans",
            description = "Returns paginated loans for the authenticated student. Supports `page`, `size`, and `sort`."
    )
    @ApiResponse(responseCode = "200", description = "Paginated student loans",
            content = @Content(schema = @Schema(implementation = PageResponse.class)))
    @OpenApiResponses.StandardProtected
    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/student/me/loans")
    public PageResponse<LoanResponse> myLoans(
            Principal principal,
            @ParameterObject @PageableDefault(size = 20, sort = "borrowedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(
                libraryService.loansForCurrentUser(libraryService.currentUser(principal.getName()), pageable),
                LoanResponse::from);
    }

    @Operation(
            summary = "List all loans",
            description = "Returns every loan in the system with pagination. Librarian role required."
    )
    @ApiResponse(responseCode = "200", description = "Paginated loans",
            content = @Content(schema = @Schema(implementation = PageResponse.class)))
    @OpenApiResponses.StandardProtected
    @PreAuthorize("hasRole('LIBRARIAN')")
    @GetMapping("/librarian/loans")
    public PageResponse<LoanResponse> allLoans(
            @ParameterObject @PageableDefault(size = 20, sort = "borrowedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(libraryService.allLoans(pageable), LoanResponse::from);
    }
}
