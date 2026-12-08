package io.ssaisriharsha.heimdall.security;

import io.ssaisriharsha.heimdall.DTOs.LoginDTO;
import io.ssaisriharsha.heimdall.DTOs.SignupDTO;
import io.ssaisriharsha.heimdall.exceptions.UsernameExistsException;
import io.ssaisriharsha.heimdall.repos.UserRepository;
import io.ssaisriharsha.heimdall.security.tokenManagement.JwtService;
import io.ssaisriharsha.heimdall.security.tokenManagement.TokenManager;
import jakarta.servlet.http.Cookie;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AuthService {
    private final UserRepository repo;
    private final UserDetailsManager userDetailsManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenManager tokenManager;
    private final Duration jwtDuration;
    private final Duration refreshTokenDuration;

    public AuthService(UserRepository repo,
                       UserDetailsManager userDetailsManager,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       TokenManager tokenManager,
                       @Value("${jwt.expiry}")
                       Duration jwtDuration,
                       @Value("${refreshToken.expiry}")
                       Duration refreshTokenDuration) {
        this.repo = repo;
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenManager = tokenManager;
        this.jwtDuration = jwtDuration;
        this.refreshTokenDuration = refreshTokenDuration;
    }

    public List<ResponseCookie> login(@Valid LoginDTO loginDTO, String audience) {
        io.ssaisriharsha.heimdall.models.SsoUser user = repo.findByUsername(loginDTO.getUsername())
                .orElseThrow(()->new BadCredentialsException("Invalid credentials!"));
        Map<String, String> tokens = null;
        if(passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            tokens = tokenManager.issueTokensForFirstTime(user.getUsername(), audience);
        }
        else throw new BadCredentialsException("Invalid credentials!");
        return createCookies(tokens, audience);
    }

    public void signup(@Valid SignupDTO signupDTO) {
        if(repo.existsByUsername(signupDTO.getUsername())){
            throw new UsernameExistsException(signupDTO.getUsername());
        }
        SsoUser userDetails = new SsoUser();
        io.ssaisriharsha.heimdall.models.SsoUser user = new io.ssaisriharsha.heimdall.models.SsoUser();
        user.setUsername(signupDTO.getUsername());
        user.setPassword(signupDTO.getPassword());
        user.setEmail(signupDTO.getEmail());
        user.setName(signupDTO.getName());
        userDetails.setSsoUser(user);
        userDetailsManager.createUser(userDetails);
    }

    public boolean jwtExistsAndValid(Cookie[] cookies) {
        if(cookies==null) return false;
        String jwt = null;
        for(Cookie cookie: cookies) {
            if(cookie.getName().equals("jwt")) {
                jwt = cookie.getValue();
            }
        }
        if(jwt==null) return false;
        try {
            jwtService.validateJWT(jwt);
        }
        catch (Exception e) {
            return false;
        }
        return true;
    }

    public List<ResponseCookie> createCookies(Map<String, String> tokens, String audience) {
        List<ResponseCookie> responseCookies = new ArrayList<>();
        tokens.forEach((k, v)->{
            Duration maxAge = k.equals("jwt")?jwtDuration:refreshTokenDuration;
            String path;
            if(k.equals("jwt")) {
                path = "/" + audience.toLowerCase();
            }
            else path = "/"+ audience.toLowerCase() + "/api/auth/refresh";
            log.info("Setting cookie {} with value {}", k, v);
            ResponseCookie cookie = ResponseCookie.from(k)
                    .value(v)
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("lax")
                    .maxAge(maxAge)
                    .path(path)
                    .build();
            responseCookies.add(cookie);
        });
        return responseCookies;
    }

    public List<ResponseCookie> getNewCookies(Cookie[] cookies, String audience) {
        Map<String, String> tokens = tokenManager.rotateTokens(cookies);
        return createCookies(tokens, audience);
    }

    public List<ResponseCookie> logout(Cookie[] cookies, String audience) {
        String jwt = null;
        for(Cookie cookie: cookies) {
            if(cookie.getName().equals("jwt")) {
                jwt = cookie.getValue();
            }
        }
        return createCookies(tokenManager.revokeTokens(jwt), audience);
    }
}
