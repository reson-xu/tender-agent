package com.tender.agent.knowledgebase.core.chunk.model;

/**
 * Represents a single output chunk.
 *
 * @param chunkNo chunk number
 * @param content chunk content
 * @param pageNo source page number
 * @param charCount content length in characters
 */
public record ChunkSlice(int chunkNo, String content, Integer pageNo, int charCount) {
}
