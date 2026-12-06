package io.ssaisriharsha.heimdall.repos;

import io.ssaisriharsha.heimdall.models.SsoUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<SsoUser, Long> {
    public Optional<SsoUser> findByUsername(String username);
    public boolean existsByUsername(String username);

    public void deleteByUsername(String username);
}
