package com.tender.agent.knowledgebase.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a retrieval search request.
 *
 * @param knowledgeBaseId target knowledge base id
 * @param queryText query text
 * @param topK max result count
 */
public record RetrievalSearchDTO(
    @NotNull(message = "knowledgeBaseId must not be null")
    Long knowledgeBaseId,

    @NotBlank(message = "queryText must not be blank")
    String queryText,

    @Min(value = 1, message = "topK must be greater than 0")
    Integer topK
) {
}
