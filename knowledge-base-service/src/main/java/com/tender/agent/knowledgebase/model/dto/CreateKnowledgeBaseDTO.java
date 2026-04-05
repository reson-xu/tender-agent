package com.tender.agent.knowledgebase.model.dto;

/**
 * Represents the input for creating a knowledge base.
 *
 * @param name knowledge base name
 * @param description knowledge base description
 */
public record CreateKnowledgeBaseDTO(String name, String description) {
}
