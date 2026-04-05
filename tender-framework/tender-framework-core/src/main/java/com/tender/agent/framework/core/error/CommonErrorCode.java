package com.tender.agent.framework.core.error;

/**
 * Provides framework-level common error codes.
 */
public enum CommonErrorCode implements ErrorCode {

    OK("OK", "success"),
    VALIDATION_ERROR("VALIDATION_ERROR", "Request validation failed"),
    NOT_FOUND("NOT_FOUND", "Requested resource was not found"),
    BIZ_ERROR("BIZ_ERROR", "Business rule validation failed"),
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "Internal server error");

    private final String code;
    private final String message;

    CommonErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
