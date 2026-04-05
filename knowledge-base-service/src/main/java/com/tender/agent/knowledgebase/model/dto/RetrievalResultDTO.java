package com.tender.agent.knowledgebase.model.dto;

/**
 * Represents a retrieval result item.
 *
 * @param knowledgeFileId source file id
 * @param fileName source file name
 * @param chunkNo chunk number
 * @param content chunk content
 * @param pageNo source page number
 * @param score retrieval score
 */
public record RetrievalResultDTO(
    Long knowledgeFileId,
    String fileName,
    Integer chunkNo,
    String content,
    Integer pageNo,
    Double score
) {
}
