package io.ssaisriharsha.heimdall.repos;

import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenStore, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshTokenStore> findByToken(String token);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshTokenStore> findBySid(UUID sid);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshTokenStore> findByTokenAndStatus(String token, RefreshTokenStore.Status status);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshTokenStore> findBySidAndAudience(UUID uuid, RefreshTokenStore.Audience audience);
}
