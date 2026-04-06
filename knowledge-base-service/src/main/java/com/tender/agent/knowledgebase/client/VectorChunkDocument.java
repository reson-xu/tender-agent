package com.tender.agent.knowledgebase.client;

import java.util.List;

/**
 * Carries one chunk document for vector indexing.
 *
 * @param knowledgeBaseId knowledge base id
 * @param knowledgeFileId knowledge file id
 * @param chunkId chunk id
 * @param chunkNo chunk sequence number
 * @param content chunk content
 * @param pageNo source page number
 * @param embedding chunk embedding
 */
public record VectorChunkDocument(
    Long knowledgeBaseId,
    Long knowledgeFileId,
    Long chunkId,
    Integer chunkNo,
    String content,
    Integer pageNo,
    List<Float> embedding
) {
}
