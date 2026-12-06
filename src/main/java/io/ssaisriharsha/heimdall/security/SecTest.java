package io.ssaisriharsha.heimdall.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SecTest {
    @GetMapping("/api/auth/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok().build();
    }
}
