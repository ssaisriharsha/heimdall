package io.ssaisriharsha.heimdall.security;

import io.ssaisriharsha.heimdall.DTOs.LoginDTO;
import io.ssaisriharsha.heimdall.DTOs.SignupDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * Login(LoginDTO): validate the DTO and load the user, and issue jwt
 * Signup(SignupDTO): validate the DTO and create a new user
 **/
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginDTO loginDTO,
                                   HttpServletRequest request,
                                   @RequestHeader(name = "x-aud") String audience) {

        boolean jwtExists = authService.jwtExistsAndValid(request.getCookies());

        if(jwtExists) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body("Already authenticated, Proceed!");
        }

        List<ResponseCookie> cookies = authService.login(loginDTO, audience.toUpperCase());
        HttpHeaders headers = new HttpHeaders();
        cookies.forEach(cookie->
                headers.add(HttpHeaders.SET_COOKIE, cookie.toString()));
        return ResponseEntity
                .status(HttpStatus.OK)
                .headers(headers)
                .build();
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody @Valid SignupDTO signupDTO) {
        authService.signup(signupDTO);
        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }

    @GetMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, @RequestHeader("x-aud") String audience) {
        List<ResponseCookie> responseCookies = authService.getNewCookies(request.getCookies(), audience.toUpperCase());
        HttpHeaders headers = new HttpHeaders();
        responseCookies.forEach(cookie->
                headers.add(HttpHeaders.SET_COOKIE, cookie.toString()));
        return ResponseEntity
                .status(200)
                .headers(headers)
                .body("Rotation successful");
    }

    @GetMapping
    public ResponseEntity<?> logout(HttpServletRequest request, @RequestHeader("x-aud") String audience) {
        List<ResponseCookie> cookies = authService.logout(request.getCookies(), audience.toUpperCase());
        HttpHeaders headers = new HttpHeaders();
        cookies.forEach(cookie->
                headers.add(HttpHeaders.SET_COOKIE, cookie.toString()));
        return ResponseEntity
                .status(200)
                .headers(headers)
                .body("Logged out!");
    }

}
