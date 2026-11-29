package com.cems.server.exception;

public class InternalSystemException extends RuntimeException {
    public InternalSystemException(String internalMessage) {
        super(internalMessage);
    }
}
