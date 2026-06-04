package com.libraryms.dto.book;

import com.libraryms.models.Book;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Book catalog entry")
public record BookResponse(
        @Schema(description = "Book ID", example = "1")
        Long id,
        @Schema(description = "ISBN", example = "9780143127741")
        String isbn,
        @Schema(description = "Book title", example = "The Great Gatsby")
        String title,
        @Schema(description = "Author name", example = "F. Scott Fitzgerald")
        String author,
        @Schema(description = "Total copies", example = "5")
        int totalCopies,
        @Schema(description = "Available copies", example = "3")
        int availableCopies
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getTotalCopies(),
                book.getAvailableCopies()
        );
    }
}
