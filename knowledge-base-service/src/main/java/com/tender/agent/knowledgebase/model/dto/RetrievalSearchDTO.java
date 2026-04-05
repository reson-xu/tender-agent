package com.tender.agent.knowledgebase.model.dto;

/**
 * Represents a retrieval search request.
 *
 * @param knowledgeBaseId target knowledge base id
 * @param queryText query text
 * @param topK max result count
 */
public record RetrievalSearchDTO(Long knowledgeBaseId, String queryText, Integer topK) {
}
