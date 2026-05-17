package com.example.bai5.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(WishLimitExceededException.class)
    public ResponseEntity<Map<String, String>> handleWishLimit(WishLimitExceededException wishLimitExceededException) {
        Map<String, String> error = new HashMap<>();
        error.put("message", wishLimitExceededException.getMessage());
        return new ResponseEntity<>(
                error,
                HttpStatus.FORBIDDEN
        );
    }

    @ExceptionHandler(InvalidWishException.class)
    public ResponseEntity<Map<String, String>> handleInvalidWish(InvalidWishException invalidWishException) {
        Map<String, String> error = new HashMap<>();
        error.put("message", invalidWishException.getMessage());
        return new ResponseEntity<>(
                error,
                HttpStatus.BAD_REQUEST
        );
    }
}
