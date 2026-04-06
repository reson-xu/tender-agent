package com.tender.agent.knowledgebase.enums;

import com.tender.agent.framework.core.error.ErrorCode;

/**
 * Defines business error codes for the knowledge base service.
 */
public enum KnowledgeBaseErrorCode implements ErrorCode {

    KNOWLEDGE_BASE_NOT_FOUND("KNOWLEDGE_BASE_NOT_FOUND", "Knowledge base was not found"),
    KNOWLEDGE_FILE_NOT_FOUND("KNOWLEDGE_FILE_NOT_FOUND", "Knowledge file was not found"),
    KNOWLEDGE_FILE_CONTENT_MISSING("KNOWLEDGE_FILE_CONTENT_MISSING", "Knowledge file content is missing"),
    INVALID_FILE_CONTENT("INVALID_FILE_CONTENT", "File content is invalid"),
    FILE_INDEX_FAILED("FILE_INDEX_FAILED", "File indexing failed");

    private final String code;
    private final String message;

    KnowledgeBaseErrorCode(String code, String message) {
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
