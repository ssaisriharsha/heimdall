package io.ssaisriharsha.heimdall.security.tokenManagement;

import io.ssaisriharsha.heimdall.models.SsoUser;
import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import io.ssaisriharsha.heimdall.repos.RefreshTokenRepository;
import io.ssaisriharsha.heimdall.repos.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Issues jwt and refresh tokens
@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
@Slf4j
public class TokenManager {
    JwtService jwtService;
    RefreshTokenGenerator refreshTokenGenerator;
    RefreshTokenRepository refreshTokenRepository;
    UserRepository userRepository;
    StringRedisTemplate template;
    String redisAuthKey = "heimdall:authentication:sid:";


    @Transactional
    public Map<String, String> issueTokensForFirstTime(String username, String audience) {
        String refreshToken = refreshTokenGenerator.generateToken();
        RefreshTokenStore tokenStore = saveNewRefreshToken(username, refreshToken, 1, audience);
        return getTokensMap(username, refreshToken, tokenStore, audience);
    }

    public RefreshTokenStore saveNewRefreshToken(String username, String refreshToken, int version, String audience) {
        RefreshTokenStore tokenStore = new RefreshTokenStore();
        SsoUser user = userRepository.findByUsername(username).get();
        tokenStore.setToken(DigestUtils.sha256Hex(refreshToken));
        log.info("Saved hash: {}", tokenStore.getToken());
        tokenStore.setVersion(version);
        tokenStore.setStatus(RefreshTokenStore.Status.IN_USE);
        tokenStore.setUser(user);
        tokenStore.setAudience(RefreshTokenStore.Audience.valueOf(audience));
        refreshTokenRepository.save(tokenStore);
        template.opsForValue().append(redisAuthKey+tokenStore.getSid().toString(),
                String.valueOf(tokenStore.getVersion()));
        return tokenStore;
    }

    @Transactional
    public Map<String, String> revokeTokens(String sid, String audience) {
        RefreshTokenStore tokenStore = refreshTokenRepository.findBySidAndAudience(UUID.fromString(sid),
                RefreshTokenStore.Audience.valueOf(audience)).get();
        template.opsForValue().getAndDelete(redisAuthKey+sid); //TODO: Dual write problem
        tokenStore.setStatus(RefreshTokenStore.Status.ROTATED);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("jwt", "");
        tokens.put("refreshToken", "");
        return tokens;
    }

    @Transactional
    public Map<String, String> rotateTokens(Cookie[] cookies) {
        String oldRefreshToken = null;
        for(Cookie cookie: cookies) {
            if(cookie.getName().equals("refreshToken")) {
                oldRefreshToken = cookie.getValue();
            }
        }
        RefreshTokenStore tokenStore = refreshTokenRepository
                .findByToken(DigestUtils.sha256Hex(oldRefreshToken))
                .orElseThrow(()->new BadCredentialsException("Invalid refresh token supplied."));
        String username = tokenStore.getUser().getUsername();
        String audience = tokenStore.getAudience().toString();
        return reissueTokens(username, tokenStore, audience);
    }

    private Map<String, String> reissueTokens(String username, RefreshTokenStore tokenStore, String audience) {
        String newRefreshToken = refreshTokenGenerator.generateToken();
        tokenStore.setStatus(RefreshTokenStore.Status.ROTATED);
        RefreshTokenStore newTokenStore = saveNewRefreshToken(username,
                newRefreshToken,
                tokenStore.getVersion()+1,
                audience);
        template.opsForValue().getAndDelete(redisAuthKey+tokenStore.getSid());
        template.opsForValue().append(redisAuthKey+newTokenStore.getSid(),
                String.valueOf(newTokenStore.getVersion()));
        return getTokensMap(username, newRefreshToken, newTokenStore, audience);
    }

    @NonNull
    private Map<String, String> getTokensMap(String username, String refreshToken, RefreshTokenStore tokenStore, String audience) {
        String jwt = jwtService.issueJWT(username,
                tokenStore.getSid().toString(),
                tokenStore.getVersion(),
                audience);
        Map<String, String> tokens = new HashMap<>();
        tokens.put("jwt", jwt);
        tokens.put("refreshToken", refreshToken);
        return tokens;
    }
}
