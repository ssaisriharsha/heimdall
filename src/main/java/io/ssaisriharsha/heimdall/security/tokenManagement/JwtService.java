package io.ssaisriharsha.heimdall.security.tokenManagement;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import io.ssaisriharsha.heimdall.repos.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class JwtService {
    private final String appName;
    private final Duration jwtExpiry;
    private final PrivateKey privateKey;

    public JwtService(@Value("${spring.application.name}") String appName,
                      @Value("${jwt.expiry}") Duration jwtExpiry,
                      @Value("${jwt.private_key.alg}")
                      String alg,
                      @Value("${jwt.private_key.path}")
                      String keyPath) throws Exception {
        this.appName = appName;
        this.jwtExpiry = jwtExpiry;

        byte[] keyBytes = Decoders.BASE64.decode(KeyLoader.loadPrivateKey(keyPath));
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory factory = KeyFactory.getInstance(alg);
        this.privateKey = factory.generatePrivate(spec);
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
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
        return jwt;
    }
}
