package com.tender.agent.knowledgebase.core.ingest.model;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkOptions;
import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import java.util.Objects;

/**
 * Represents the input for the ingest pipeline.
 *
 * @param parseRequest parse request
 * @param chunkOptions chunk options
 */
public record IngestRequest(ParseRequest parseRequest, ChunkOptions chunkOptions) {

    public IngestRequest {
        Objects.requireNonNull(parseRequest, "parseRequest must not be null");
        Objects.requireNonNull(chunkOptions, "chunkOptions must not be null");
    }
}
