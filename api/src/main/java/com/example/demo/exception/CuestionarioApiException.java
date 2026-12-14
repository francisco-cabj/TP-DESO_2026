package com.example.demo.exception;

public class CuestionarioApiException extends RuntimeException {
    private final String code;

    public CuestionarioApiException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
