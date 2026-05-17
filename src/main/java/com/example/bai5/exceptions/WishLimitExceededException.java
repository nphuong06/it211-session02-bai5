package com.example.bai5.exceptions;

public class WishLimitExceededException extends RuntimeException {
    public WishLimitExceededException(String message) {
        super(message);
    }
}
