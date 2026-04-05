package com.tender.agent.knowledgebase.core.parse.model;

import java.util.Objects;

/**
 * Represents a parse request for raw document content.
 *
 * @param documentName document name
 * @param contentType document content type
 * @param content raw document content
 */
public record ParseRequest(String documentName, String contentType, String content) {

    public ParseRequest {
        Objects.requireNonNull(documentName, "documentName must not be null");
        Objects.requireNonNull(content, "content must not be null");
    }
}
