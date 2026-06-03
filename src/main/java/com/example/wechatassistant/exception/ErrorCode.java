package com.example.wechatassistant.exception;

public enum ErrorCode {

    PARAM_ERROR(400, "Parameter error"),
    NOT_FOUND(404, "Resource not found"),
    THIRD_PARTY_ERROR(502, "Third-party API call failed"),
    SYSTEM_ERROR(500, "System error");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
