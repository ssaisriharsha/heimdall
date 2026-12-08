package io.ssaisriharsha.heimdall.repos;

import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenStore, Long> {
    Optional<RefreshTokenStore> findByToken(String token);
    Optional<RefreshTokenStore> findBySid(UUID sid);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshTokenStore> findByTokenAndStatus(String token, RefreshTokenStore.Status status);
    Optional<RefreshTokenStore> findBySidAndStatus(UUID sid, RefreshTokenStore.Status status);
}
