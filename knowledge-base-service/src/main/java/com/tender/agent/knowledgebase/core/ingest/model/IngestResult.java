package com.tender.agent.knowledgebase.core.ingest.model;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import java.util.Objects;

/**
 * Represents the output of the ingest pipeline.
 *
 * @param parsedDocument parsed document
 * @param chunkResult chunk result
 */
public record IngestResult(ParsedDocument parsedDocument, ChunkResult chunkResult) {

    public IngestResult {
        Objects.requireNonNull(parsedDocument, "parsedDocument must not be null");
        Objects.requireNonNull(chunkResult, "chunkResult must not be null");
    }
}
