package com.tender.agent.knowledgebase.model.dto;

import com.tender.agent.knowledgebase.enums.KnowledgeFileIndexStatus;
import java.time.LocalDateTime;

/**
 * Represents a knowledge file view.
 *
 * @param id file id
 * @param knowledgeBaseId knowledge base id
 * @param fileName file name
 * @param contentType content type
 * @param fileSize file size
 * @param indexStatus index status
 * @param errorMessage error message
 * @param createdAt created time
 * @param updatedAt updated time
 */
public record KnowledgeFileDTO(
    Long id,
    Long knowledgeBaseId,
    String fileName,
    String contentType,
    Long fileSize,
    KnowledgeFileIndexStatus indexStatus,
    String errorMessage,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
