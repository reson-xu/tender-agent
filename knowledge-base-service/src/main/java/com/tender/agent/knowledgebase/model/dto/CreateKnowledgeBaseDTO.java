package com.tender.agent.knowledgebase.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents the input for creating a knowledge base.
 *
 * @param name knowledge base name
 * @param description knowledge base description
 */
public record CreateKnowledgeBaseDTO(
    @NotBlank(message = "name must not be blank")
    @Size(max = 100, message = "name length must be less than or equal to 100")
    String name,

    @Size(max = 500, message = "description length must be less than or equal to 500")
    String description
) {
}
