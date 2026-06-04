package com.libraryms.service;

import com.libraryms.models.LibraryUser;
import com.libraryms.models.RefreshToken;
import com.libraryms.repository.RefreshTokenRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken save(String token, LibraryUser user, Instant expiresAt) {
        revokeAllActiveTokens(user);
        return refreshTokenRepository.save(new RefreshToken(token, user, expiresAt, false));
    }

    public Optional<RefreshToken> findActive(String token) {
        return refreshTokenRepository.findByToken(token)
                .filter(found -> !found.isRevoked())
                .filter(found -> found.getExpiresAt().isAfter(Instant.now()));
    }

    public void revoke(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(found -> {
            found.revoke();
            refreshTokenRepository.save(found);
        });
    }

    public void revokeAllActiveTokens(LibraryUser user) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findByUserAndRevokedFalseAndExpiresAtAfter(user, Instant.now());
        for (RefreshToken refreshToken : activeTokens) {
            refreshToken.revoke();
        }
        refreshTokenRepository.saveAll(activeTokens);
    }

    public void purgeExpiredTokens() {
        refreshTokenRepository.deleteByExpiresAtBefore(Instant.now());
    }
}
