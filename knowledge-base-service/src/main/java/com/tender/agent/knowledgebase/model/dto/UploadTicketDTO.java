package com.tender.agent.knowledgebase.model.dto;

/**
 * Represents an upload ticket for one knowledge file.
 *
 * @param fileId file id
 * @param storageBucket storage bucket
 * @param storageKey storage key
 * @param uploadUrl upload url
 */
public record UploadTicketDTO(Long fileId, String storageBucket, String storageKey, String uploadUrl) {
}
