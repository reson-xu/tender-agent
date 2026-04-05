package com.tender.agent.knowledgebase.core.parse.model;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Represents a parse request for raw document content.
 *
 * @param documentName document name
 * @param contentType document content type
 * @param content raw document content bytes
 */
public record ParseRequest(String documentName, String contentType, byte[] content) {

    public ParseRequest {
        Objects.requireNonNull(documentName, "documentName must not be null");
        Objects.requireNonNull(content, "content must not be null");
        content = content.clone();
    }

    /**
     * Creates a parse request from text content.
     *
     * @param documentName document name
     * @param contentType document content type
     * @param content text content
     * @return parse request
     */
    public static ParseRequest fromText(String documentName, String contentType, String content) {
        return fromText(documentName, contentType, content, StandardCharsets.UTF_8);
    }

    /**
     * Creates a parse request from text content with an explicit charset.
     *
     * @param documentName document name
     * @param contentType document content type
     * @param content text content
     * @param charset charset used to encode the text
     * @return parse request
     */
    public static ParseRequest fromText(String documentName, String contentType, String content, Charset charset) {
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(charset, "charset must not be null");
        return new ParseRequest(documentName, contentType, content.getBytes(charset));
    }
}
