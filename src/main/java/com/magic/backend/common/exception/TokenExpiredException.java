package com.magic.backend.common.exception;

public class TokenExpiredException extends BusinessException {
    public TokenExpiredException(String message) {
        super(message);
    }
}
