package io.ssaisriharsha.heimdall.security.tokenManagement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
@Slf4j
public class RefreshTokenGenerator {
    private final SecureRandom random = new SecureRandom();
    private final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

    public String generateToken() {
        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);
        String token = encoder.encodeToString(randomBytes);
        log.info("Generated token: {}", token);
        return token;
    }
}
