package io.ssaisriharsha.heimdall.aspects;

import io.ssaisriharsha.heimdall.exceptions.RefreshTokenNotFoundException;
import io.ssaisriharsha.heimdall.exceptions.UsernameExistsException;
import io.ssaisriharsha.heimdall.models.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class ExceptionHandler {
    @org.springframework.web.bind.annotation.ExceptionHandler(UsernameExistsException.class)
    public ResponseEntity<ErrorResponse> handleUsernameExistsException(UsernameExistsException e) {
        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.CONFLICT, e.getMessage());
        return ResponseEntity.status(409).body(errorResponse);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler({BadCredentialsException.class, RefreshTokenNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentialsException(RuntimeException e) {
        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNAUTHORIZED, e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED.value()).body(errorResponse);
    }
}
