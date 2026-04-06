package com.tender.agent.framework.core.exception;

import com.tender.agent.framework.core.error.ErrorCode;
import java.util.Objects;

/**
 * Represents the base runtime exception carrying a structured error code.
 */
public abstract class BaseException extends RuntimeException {

    private final ErrorCode errorCode;

    /**
     * Creates an exception with the default message from the supplied error code.
     *
     * @param errorCode the structured error code
     */
    protected BaseException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage());
    }

    /**
     * Creates an exception with a custom message.
     *
     * @param errorCode the structured error code
     * @param message the exception message
     */
    protected BaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = Objects.requireNonNull(errorCode, "errorCode must not be null");
    }

    /**
     * Returns the structured error code.
     *
     * @return the error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
