package com.tender.agent.framework.core.error;

/**
 * Defines the minimal contract for framework and business error codes.
 */
public interface ErrorCode {

    /**
     * Returns the stable machine-readable error code.
     *
     * @return the error code value
     */
    String getCode();

    /**
     * Returns the default human-readable error message.
     *
     * @return the default message
     */
    String getMessage();
}
