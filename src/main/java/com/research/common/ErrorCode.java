package com.research.common;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    VALIDATION_FAILED(HttpStatus.UNPROCESSABLE_CONTENT),
    NOT_FOUND(HttpStatus.NOT_FOUND),

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),

    FILE_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE),
    FORBIDDEN(HttpStatus.FORBIDDEN),

    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status(){
        return status;
    }
}
