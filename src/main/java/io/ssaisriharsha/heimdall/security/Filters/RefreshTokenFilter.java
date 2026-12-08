package io.ssaisriharsha.heimdall.security.Filters;

import io.ssaisriharsha.heimdall.exceptions.RefreshTokenNotFoundException;
import io.ssaisriharsha.heimdall.models.RefreshTokenStore;
import io.ssaisriharsha.heimdall.repos.RefreshTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.sql.Date;
import java.time.Duration;
import java.time.Instant;

@Component
@FieldDefaults(makeFinal = true, level= AccessLevel.PRIVATE)
@Slf4j
public class RefreshTokenFilter extends OncePerRequestFilter {
    HandlerExceptionResolver resolver;
    RefreshTokenRepository refreshTokenRepository;
    Duration refreshTokenValidity;

    public RefreshTokenFilter(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver,
                              RefreshTokenRepository refreshTokenRepository,
                              @Value("${refreshToken.expiry}")
                              Duration refreshTokenValidity) {
        this.resolver = resolver;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenValidity = refreshTokenValidity;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain filterChain) throws ServletException, IOException {
        String refreshToken = null;
        if(req.getCookies()!=null) {
            for(Cookie cookie: req.getCookies()) {
                if(cookie.getName().equals("refreshToken")) {
                    refreshToken = cookie.getValue();
                }
            }
        }
        else resolver.resolveException(req, res, null, new BadCredentialsException("No credentials found!"));
        if(refreshToken==null) {
            resolver.resolveException(req, res, null, new RefreshTokenNotFoundException());
        }
        log.info("Searching for refresh token: {}", refreshToken);
        log.info("Corresponding hash: {}", DigestUtils.sha512Hex(refreshToken));
        RefreshTokenStore tokenStore = refreshTokenRepository.findByTokenAndStatus(DigestUtils.sha256Hex(refreshToken),
                RefreshTokenStore.Status.IN_USE).orElse(null);
        log.info("found!!");
        if(tokenStore==null||!isValidRefreshToken(tokenStore)) {
            resolver.resolveException(req, res, null, new BadCredentialsException("Invalid refresh token supplied!"));
        }
        filterChain.doFilter(req, res);
    }

    public boolean isValidRefreshToken(RefreshTokenStore tokenStore) {
        boolean expired = Date.from(Instant.now())
                .after(Date
                        .from(tokenStore
                                .getCreatedAt()
                                .toInstant()
                                .plus(refreshTokenValidity)));
        if(expired) {
            tokenStore.setStatus(RefreshTokenStore.Status.ROTATED);
            return false;
        }
        boolean rotated = tokenStore.getStatus().equals(RefreshTokenStore.Status.ROTATED);
        return !rotated;
    }
}
