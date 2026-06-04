package com.libraryms.controllers;

import com.libraryms.config.OpenApiResponses;
import com.libraryms.dto.common.PageResponse;
import com.libraryms.dto.notification.NotificationResponse;
import com.libraryms.service.LibraryService;
import com.libraryms.service.NotificationService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications")
@SecurityRequirement(name = OpenApiResponses.BEARER_AUTH)
public class NotificationController {

    private final LibraryService libraryService;
    private final NotificationService notificationService;

    public NotificationController(LibraryService libraryService, NotificationService notificationService) {
        this.libraryService = libraryService;
        this.notificationService = notificationService;
    }

    @Operation(
            summary = "List my notifications",
            description = "Returns paginated in-app alerts. Supports `page`, `size`, and `sort` query parameters."
    )
    @ApiResponse(responseCode = "200", description = "Paginated user notifications",
            content = @Content(schema = @Schema(implementation = PageResponse.class)))
    @OpenApiResponses.StandardProtected
    @GetMapping
    public PageResponse<NotificationResponse> list(
            Principal principal,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(
                notificationService.forUser(libraryService.currentUser(principal.getName()), pageable),
                NotificationResponse::from);
    }

    @Operation(summary = "Mark notification as read", description = "Marks a single notification as read for the current user.")
    @ApiResponse(responseCode = "200", description = "Notification updated",
            content = @Content(schema = @Schema(implementation = NotificationResponse.class)))
    @OpenApiResponses.StandardProtected
    @PostMapping("/{id}/read")
    public NotificationResponse markRead(
            @Parameter(description = "Notification ID", example = "1") @PathVariable Long id,
            Principal principal) {
        var currentUser = libraryService.currentUser(principal.getName());
        return NotificationResponse.from(notificationService.markReadForUser(id, currentUser));
    }
}
