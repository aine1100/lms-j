package com.libraryms.repository;

import com.libraryms.models.LibraryUser;
import com.libraryms.models.RefreshToken;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    List<RefreshToken> findByUserAndRevokedFalseAndExpiresAtAfter(LibraryUser user, Instant now);

    void deleteByExpiresAtBefore(Instant now);
}
