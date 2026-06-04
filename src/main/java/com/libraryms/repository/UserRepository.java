package com.libraryms.repository;

import com.libraryms.models.LibraryUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<LibraryUser, Long> {

    Optional<LibraryUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
