package com.libraryms.config;

import com.libraryms.enums.Role;
import com.libraryms.models.Book;
import com.libraryms.models.LibraryUser;
import com.libraryms.repository.BookRepository;
import com.libraryms.repository.UserRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(UserRepository userRepository,
                                   BookRepository bookRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("librarian@libraryms.local")) {
                userRepository.save(new LibraryUser(
                        "Main Librarian",
                        "librarian@libraryms.local",
                        passwordEncoder.encode("librarian123"),
                        Role.LIBRARIAN,
                        true,
                        true
                ));
            }

            if (!userRepository.existsByEmail("student@libraryms.local")) {
                userRepository.save(new LibraryUser(
                        "Sample Student",
                        "student@libraryms.local",
                        passwordEncoder.encode("student123"),
                        Role.STUDENT,
                        true,
                        true
                ));
            }

            if (bookRepository.count() == 0) {
                bookRepository.saveAll(List.of(
                        new Book("9780132350884", "Clean Code", "Robert C. Martin", 4, 4),
                        new Book("9781617294945", "Spring in Action", "Craig Walls", 3, 3),
                        new Book("9780134685991", "Effective Java", "Joshua Bloch", 5, 5)
                ));
            }
        };
    }
}
