package com.tender.agent.knowledgebase.model.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Represents the input for completing a file upload.
 *
 * @param base64Content uploaded file content encoded with base64
 */
public record CompleteUploadDTO(
    @NotBlank(message = "base64Content must not be blank")
    String base64Content
) {
}
