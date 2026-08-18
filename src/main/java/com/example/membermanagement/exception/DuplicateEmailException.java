package com.example.membermanagement.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("A member already exists with email: " + email);
    }
}
