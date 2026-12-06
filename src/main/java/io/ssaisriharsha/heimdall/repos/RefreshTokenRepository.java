package io.ssaisriharsha.heimdall.repos;

import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenStore, Long> {
    Optional<RefreshTokenStore> findByToken(String token);
    Optional<RefreshTokenStore> findBySid(UUID sid);
}
