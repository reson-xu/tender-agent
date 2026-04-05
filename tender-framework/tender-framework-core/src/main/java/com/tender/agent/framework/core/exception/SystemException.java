package com.tender.agent.framework.core.exception;

import com.tender.agent.framework.core.error.ErrorCode;

/**
 * Indicates an unexpected framework or infrastructure exception.
 */
public class SystemException extends BaseException {

    /**
     * Creates a system exception with the default error message.
     *
     * @param errorCode the system error code
     */
    public SystemException(ErrorCode errorCode) {
        super(errorCode);
    }

    /**
     * Creates a system exception with a custom message.
     *
     * @param errorCode the system error code
     * @param message the custom message
     */
    public SystemException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
