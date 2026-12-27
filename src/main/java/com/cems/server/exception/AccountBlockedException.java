package com.cems.server.exception;

import org.springframework.security.core.AuthenticationException;

public class AccountBlockedException extends AuthenticationException {

    private final String code;

    public AccountBlockedException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}