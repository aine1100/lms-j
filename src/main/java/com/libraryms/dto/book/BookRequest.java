package com.libraryms.dto.book;

import com.libraryms.models.Book;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Book create/update payload")
public record BookRequest(
        @Schema(description = "ISBN-10 or ISBN-13", example = "9780143127741")
        @NotBlank @Pattern(regexp = "^[0-9Xx-]{10,17}$", message = "ISBN must be 10 to 17 digits or dashes") String isbn,
        @Schema(description = "Book title", example = "The Great Gatsby")
        @NotBlank @Size(min = 2, max = 180) String title,
        @Schema(description = "Author name", example = "F. Scott Fitzgerald")
        @NotBlank @Size(min = 2, max = 120) String author,
        @Schema(description = "Total copies owned by the library", example = "5", minimum = "1")
        @Min(1) int totalCopies,
        @Schema(description = "Copies currently available to borrow", example = "5", minimum = "0")
        @Min(0) int availableCopies
) {
    public Book toEntity() {
        return new Book(isbn, title, author, totalCopies, availableCopies);
    }
}
