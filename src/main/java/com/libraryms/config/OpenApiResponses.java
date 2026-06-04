package com.libraryms.config;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class OpenApiResponses {

    public static final String BEARER_AUTH = "bearerAuth";

    private OpenApiResponses() {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Invalid request or business rule violation",
                    content = @Content(schema = @Schema(implementation = ErrorBody.class),
                            examples = @ExampleObject(value = "{\"error\":\"An account already exists for that email\"}"))),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT",
                    content = @Content(schema = @Schema(implementation = ErrorBody.class),
                            examples = @ExampleObject(value = "{\"error\":\"Unauthorized\"}"))),
            @ApiResponse(responseCode = "403", description = "Authenticated but not allowed for this role",
                    content = @Content(schema = @Schema(implementation = ErrorBody.class),
                            examples = @ExampleObject(value = "{\"error\":\"Access Denied\"}"))),
            @ApiResponse(responseCode = "404", description = "Resource not found",
                    content = @Content(schema = @Schema(implementation = ErrorBody.class),
                            examples = @ExampleObject(value = "{\"error\":\"Book not found\"}")))
    })
    public @interface StandardProtected {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Invalid request or business rule violation",
                    content = @Content(schema = @Schema(implementation = ErrorBody.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials or token",
                    content = @Content(schema = @Schema(implementation = ErrorBody.class)))
    })
    public @interface StandardPublic {
    }

    @Schema(description = "Standard API error payload")
    public record ErrorBody(
            @Schema(description = "Human-readable error message", example = "Validation failed")
            String error
    ) {
    }
}
