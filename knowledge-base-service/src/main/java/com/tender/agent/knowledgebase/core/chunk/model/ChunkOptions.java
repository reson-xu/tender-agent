package com.tender.agent.knowledgebase.core.chunk.model;

/**
 * Represents configurable chunking options.
 *
 * @param mode chunking mode
 * @param maxLength maximum chunk length in characters
 * @param overlap overlap size in characters
 */
public record ChunkOptions(ChunkMode mode, int maxLength, int overlap) {

    public ChunkOptions {
        if (mode == null) {
            throw new IllegalArgumentException("mode must not be null");
        }
        if (maxLength <= 0) {
            throw new IllegalArgumentException("maxLength must be greater than 0");
        }
        if (overlap < 0 || overlap >= maxLength) {
            throw new IllegalArgumentException("overlap must be between 0 and maxLength - 1");
        }
    }
}
