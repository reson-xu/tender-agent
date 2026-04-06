package com.tender.agent.framework.core.exception;

import com.tender.agent.framework.core.error.ErrorCode;

/**
 * Indicates a business rule exception that can be returned directly to callers.
 */
public class BizException extends BaseException {

    /**
     * Creates a business exception with the default error message.
     *
     * @param errorCode the business error code
     */
    public BizException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Creates a business exception with a custom message.
     *
     * @param errorCode the business error code
     * @param message the custom message
     */
    public BizException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
