package com.tender.agent.knowledgebase.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Represents the input for applying for an upload ticket.
 *
 * @param fileName file name
 * @param contentType content type
 * @param fileSize file size in bytes
 */
public record ApplyUploadTicketDTO(
    @NotBlank(message = "fileName must not be blank")
    @Size(max = 255, message = "fileName length must be less than or equal to 255")
    String fileName,

    @NotBlank(message = "contentType must not be blank")
    @Size(max = 100, message = "contentType length must be less than or equal to 100")
    String contentType,

    @NotNull(message = "fileSize must not be null")
    @Min(value = 1, message = "fileSize must be greater than 0")
    Long fileSize
) {
}
