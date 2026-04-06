package com.tender.agent.framework.web.test.controller;

import com.tender.agent.framework.core.error.ErrorCode;
import com.tender.agent.framework.core.exception.BizException;
import com.tender.agent.framework.core.response.Response;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Provides test-only endpoints to verify framework web behavior.
 */
@Validated
@RestController
@RequestMapping("/api/test")
public class TestFrameworkController {

    /**
     * Returns a successful response for logging verification.
     *
     * @param keyword the sample query parameter
     * @return the standardized success response
     */
    @GetMapping("/success")
    public Response<Map<String, String>> success(@RequestParam String keyword) {
        return Response.success(Map.of("keyword", keyword));
    }

    /**
     * Throws a business exception.
     */
    @GetMapping("/biz")
    public Response<Void> bizError() {
        throw new BizException(TestErrorCode.KNOWLEDGE_BASE_EXISTS, "Knowledge base already exists");
    }

    /**
     * Throws an unexpected exception.
     */
    @GetMapping("/error")
    public Response<Void> unexpectedError() {
        throw new IllegalStateException("boom");
    }

    /**
     * Triggers method-level validation.
     *
     * @param page the page number
     * @return the standardized success response
     */
    @GetMapping("/constraint")
    public Response<Map<String, Integer>> constraint(@RequestParam @Min(1) int page) {
        return Response.success(Map.of("page", page));
    }

    /**
     * Triggers request-body validation.
     *
     * @param request the request payload
     * @return the standardized success response
     */
    @PostMapping("/validate")
    public Response<CreatePayload> validate(@Valid @RequestBody CreatePayload request) {
        return Response.success(request);
    }

    /**
     * Accepts a sensitive payload for log masking verification.
     *
     * @param payload the request payload
     * @return the standardized success response
     */
    @PostMapping("/sensitive")
    public Response<Map<String, Object>> sensitive(@RequestBody Map<String, Object> payload) {
        return Response.success(payload);
    }

    /**
     * Accepts an uploaded file for multipart log sanitization verification.
     *
     * @param file the uploaded file
     * @return the standardized success response
     */
    @PostMapping("/upload")
    public Response<String> upload(@RequestParam("file") MultipartFile file) {
        return Response.success(file.getOriginalFilename());
    }

    /**
     * Represents a validation test payload.
     *
     * @param name the payload name
     */
    public record CreatePayload(@NotBlank String name) {
    }

    private enum TestErrorCode implements ErrorCode {
        KNOWLEDGE_BASE_EXISTS("KNOWLEDGE_BASE_EXISTS", "Knowledge base already exists");

        private final String code;
        private final String message;

        TestErrorCode(String code, String message) {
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
}
