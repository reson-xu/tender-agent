package com.tender.agent.knowledgebase.client;

/**
 * Carries one vector retrieval hit.
 *
 * @param knowledgeFileId knowledge file id
 * @param chunkNo chunk sequence number
 * @param content chunk content
 * @param pageNo source page number
 * @param score similarity score
 */
public record VectorSearchHit(
    Long knowledgeFileId,
    Integer chunkNo,
    String content,
    Integer pageNo,
    Double score
) {
}
