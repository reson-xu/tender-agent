package com.tender.agent.knowledgebase.core.chunk.model;

import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import java.util.Objects;

/**
 * Represents the input context for chunking.
 *
 * @param parsedDocument parsed document
 * @param options chunk options
 */
public record ChunkContext(ParsedDocument parsedDocument, ChunkOptions options) {

    public ChunkContext {
        Objects.requireNonNull(parsedDocument, "parsedDocument must not be null");
        Objects.requireNonNull(options, "options must not be null");
    }
}
