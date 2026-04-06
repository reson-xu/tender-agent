package com.tender.agent.knowledgebase.core.chunk.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents the chunking output.
 *
 * @param slices chunk slices
 */
public record ChunkResult(List<ChunkSlice> slices) {

    public ChunkResult {
        Objects.requireNonNull(slices, "slices must not be null");
        slices = List.copyOf(slices);
    }
}
