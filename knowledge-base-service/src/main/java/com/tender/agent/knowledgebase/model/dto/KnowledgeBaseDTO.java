package com.tender.agent.knowledgebase.model.dto;

import com.tender.agent.knowledgebase.enums.KnowledgeBaseStatus;

/**
 * Represents a knowledge base view.
 *
 * @param id knowledge base id
 * @param name knowledge base name
 * @param description knowledge base description
 * @param status knowledge base status
 */
public record KnowledgeBaseDTO(Long id, String name, String description, KnowledgeBaseStatus status) {
}
