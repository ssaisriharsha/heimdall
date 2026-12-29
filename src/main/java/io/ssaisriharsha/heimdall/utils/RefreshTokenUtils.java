package io.ssaisriharsha.heimdall.utils;

import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import io.ssaisriharsha.heimdall.repos.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RefreshTokenUtils {
    private final RefreshTokenRepository repo;
    @Transactional
    public RefreshTokenStore validate(String refreshToken) {
        return repo.findByTokenAndStatus(DigestUtils.sha256Hex(refreshToken),
                RefreshTokenStore.Status.IN_USE).orElse(null);
    }
}
