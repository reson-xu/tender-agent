package com.tender.agent.framework.web.exception;

import com.tender.agent.framework.core.error.CommonErrorCode;
import com.tender.agent.framework.core.error.ErrorCode;
import com.tender.agent.framework.core.exception.BaseException;
import com.tender.agent.framework.core.exception.BizException;
import com.tender.agent.framework.core.response.Response;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Converts framework and validation exceptions into the standard response envelope.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles request-body validation failures.
     *
     * @param exception the validation exception
     * @return the standardized validation response
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        return buildFailure(CommonErrorCode.VALIDATION_ERROR, extractBindingMessage(exception.getBindingResult()),
            HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles binding validation failures from query parameters and form objects.
     *
     * @param exception the binding exception
     * @return the standardized validation response
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Response<Void>> handleBindException(BindException exception) {
        return buildFailure(CommonErrorCode.VALIDATION_ERROR, extractBindingMessage(exception.getBindingResult()),
            HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles constraint validation failures.
     *
     * @param exception the constraint validation exception
     * @return the standardized validation response
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Response<Void>> handleConstraintViolation(ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
            .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
            .collect(Collectors.joining("; "));
        return buildFailure(CommonErrorCode.VALIDATION_ERROR, message, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles business exceptions.
     *
     * @param exception the business exception
     * @return the standardized business error response
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Response<Void>> handleBizException(BizException exception) {
        HttpStatus status = CommonErrorCode.NOT_FOUND.getCode().equals(exception.getErrorCode().getCode())
            ? HttpStatus.NOT_FOUND
            : HttpStatus.BAD_REQUEST;
        return buildFailure(exception.getErrorCode(), exception.getMessage(), status);
    }

    /**
     * Handles structured framework exceptions.
     *
     * @param exception the framework exception
     * @return the standardized framework error response
     */
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<Response<Void>> handleBaseException(BaseException exception) {
        return buildFailure(exception.getErrorCode(), exception.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Handles unexpected exceptions.
     *
     * @param exception the unexpected exception
     * @return the standardized internal error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<Void>> handleUnexpectedException(Exception exception) {
        return buildFailure(CommonErrorCode.INTERNAL_SERVER_ERROR, CommonErrorCode.INTERNAL_SERVER_ERROR.getMessage(),
            HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<Response<Void>> buildFailure(ErrorCode errorCode, String message, HttpStatus status) {
        return ResponseEntity.status(status).body(Response.failure(errorCode.getCode(), message));
    }

    private String extractBindingMessage(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + " " + error.getDefaultMessage())
            .orElse(CommonErrorCode.VALIDATION_ERROR.getMessage());
    }
}
