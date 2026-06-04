package com.libraryms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI libraryOpenAPI(@Value("${server.port:8080}") int serverPort) {
        return new OpenAPI()
                .info(new Info()
                        .title("Library MS API")
                        .version("v1")
                        .description("""
                                Monolithic Spring Boot library management system.

                                ## Authentication
                                1. Register with `POST /api/auth/register` — a 6-digit OTP is emailed via SMTP.
                                2. Verify with `POST /api/auth/verify-otp` — returns JWT access and refresh tokens.
                                3. Use **Authorize** above and paste: `Bearer <access-token>`

                                ## Roles
                                - **STUDENT** — borrow/return books, view own loans and notifications
                                - **LIBRARIAN** — manage books, view all loans, register librarians

                                ## Seed accounts
                                - Librarian: `librarian@libraryms.local` / `librarian123`
                                - Student: `student@libraryms.local` / `student123`
                                """)
                        .contact(new Contact().name("Library MS")))
                .addServersItem(new Server().url("http://localhost:" + serverPort).description("Local"))
                .addTagsItem(new Tag().name("Authentication").description("Registration, OTP verification, login, token refresh, and password reset"))
                .addTagsItem(new Tag().name("Account").description("Current user profile and password management"))
                .addTagsItem(new Tag().name("Books").description("Catalog browsing and librarian book management"))
                .addTagsItem(new Tag().name("Loans").description("Student borrowing and librarian loan oversight"))
                .addTagsItem(new Tag().name("Notifications").description("In-app alerts for verification, borrows, and due-date reminders"))
                .components(new Components()
                        .addSecuritySchemes(OpenApiResponses.BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT access token from login or verify-otp. Example: Bearer eyJhbG...")));
    }
}
