package io.ssaisriharsha.heimdall.security.tokenManagement;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import io.ssaisriharsha.heimdall.repos.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey secretKey;
    private final String appName;
    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration jwtExpiry;

    public JwtService(@Value("${spring.application.jwt-secret}") String jwtSecret,
                      @Value("${spring.application.name}") String appName,
                      @Value("${jwt.expiry}") Duration jwtExpiry,
                      RefreshTokenRepository refreshTokenStoreRepository) {
        byte[] hexKey = HexFormat.of().parseHex(jwtSecret);
        this.secretKey = Keys
                .hmacShaKeyFor(hexKey);
        this.appName = appName;
        this.refreshTokenRepository = refreshTokenStoreRepository;
        this.jwtExpiry = jwtExpiry;
    }
    public String issueJWT(String username, String sid, int ver, String audience) {
        Instant currentTime = Instant.now();
        String jwt = Jwts
                .builder()
                .subject(username)
                .issuedAt(Date.from(currentTime))
                .expiration(Date.from(currentTime.plus(jwtExpiry)))
                .notBefore(Date.from(currentTime))
                .claim("sid", sid)
                .claim("ver", ver)
                .issuer(appName)
                .audience()
                .add(audience)
                .and()
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
        return jwt;
    }

    public void validateJWT(String jwt) throws JwtException {
        Claims payload = extractClaims(jwt);
        Date expiry = payload.getExpiration();
        Date notBefore = payload.getNotBefore();
        Date currentTime = Date.from(Instant.now());
        int ver = payload.get("ver", Integer.class);
        String sid = payload.get("sid", String.class);

        RefreshTokenStore tokenStore = refreshTokenRepository
                .findBySid(UUID.fromString(sid)).orElseThrow(()->new JwtException("Invalid JWT"));

        if(expiry.before(currentTime)||
                currentTime.before(notBefore)||
                tokenStore.getVersion()!=ver||
                tokenStore.getStatus().equals(RefreshTokenStore.Status.ROTATED)) {
            throw new JwtException("Invalid JWT");
        }
    }

    public Claims extractClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    public String extractUsername(Claims claims) {
        return claims.getSubject();
    }
}
