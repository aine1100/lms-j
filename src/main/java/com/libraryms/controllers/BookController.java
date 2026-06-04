package com.libraryms.controllers;

import com.libraryms.config.OpenApiResponses;
import com.libraryms.dto.book.BookRequest;
import com.libraryms.dto.book.BookResponse;
import com.libraryms.dto.common.PageResponse;
import com.libraryms.service.LibraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books")
public class BookController {

    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @Operation(
            summary = "List books",
            description = "Public paginated catalog listing. Supports `page`, `size`, and `sort` query parameters."
    )
    @ApiResponse(responseCode = "200", description = "Paginated book catalog",
            content = @Content(schema = @Schema(implementation = PageResponse.class)))
    @GetMapping
    public PageResponse<BookResponse> listBooks(
            @ParameterObject @PageableDefault(size = 20, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return PageResponse.from(libraryService.findAllBooks(pageable), BookResponse::from);
    }

    @Operation(summary = "Get book by ID", description = "Public book detail. No authentication required.")
    @ApiResponse(responseCode = "200", description = "Book found",
            content = @Content(schema = @Schema(implementation = BookResponse.class)))
    @OpenApiResponses.StandardProtected
    @GetMapping("/{id}")
    public BookResponse getBook(
            @Parameter(description = "Book ID", example = "1") @PathVariable Long id) {
        return BookResponse.from(libraryService.findBook(id));
    }

    @Operation(summary = "Create a book", description = "Adds a new book to the catalog. Librarian role required.")
    @ApiResponse(responseCode = "200", description = "Book created",
            content = @Content(schema = @Schema(implementation = BookResponse.class)))
    @OpenApiResponses.StandardProtected
    @SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
    @PreAuthorize("hasRole('LIBRARIAN')")
    @PostMapping
    public BookResponse createBook(@Valid @RequestBody BookRequest request) {
        return BookResponse.from(libraryService.createBook(request.toEntity()));
    }

    @Operation(summary = "Update a book", description = "Updates an existing book. Librarian role required.")
    @ApiResponse(responseCode = "200", description = "Book updated",
            content = @Content(schema = @Schema(implementation = BookResponse.class)))
    @OpenApiResponses.StandardProtected
    @SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
    @PreAuthorize("hasRole('LIBRARIAN')")
    @PutMapping("/{id}")
    public BookResponse updateBook(
            @Parameter(description = "Book ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody BookRequest request) {
        return BookResponse.from(libraryService.updateBook(id, request.toEntity()));
    }

    @Operation(summary = "Delete a book", description = "Removes a book from the catalog. Librarian role required.")
    @ApiResponse(responseCode = "200", description = "Book deleted")
    @OpenApiResponses.StandardProtected
    @SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
    @PreAuthorize("hasRole('LIBRARIAN')")
    @DeleteMapping("/{id}")
    public void deleteBook(@Parameter(description = "Book ID", example = "1") @PathVariable Long id) {
        libraryService.deleteBook(id);
    }
}
