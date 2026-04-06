package com.tender.agent.knowledgebase.controller;

import com.tender.agent.framework.core.response.Response;
import com.tender.agent.knowledgebase.model.dto.CompleteUploadDTO;
import com.tender.agent.knowledgebase.service.file.KnowledgeFileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes knowledge file lifecycle endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/knowledge-files")
public class KnowledgeFileController {

    private final KnowledgeFileService knowledgeFileService;

    /**
     * Marks one upload as completed.
     *
     * @param knowledgeFileId file id
     * @param request upload completion request
     * @return success response
     */
    @PostMapping("/{knowledgeFileId}/complete-upload")
    public Response<Void> completeUpload(
        @PathVariable Long knowledgeFileId,
        @Valid @RequestBody CompleteUploadDTO request
    ) {
        knowledgeFileService.completeUpload(knowledgeFileId, request);
        return Response.success();
    }

    /**
     * Triggers one local index flow.
     *
     * @param knowledgeFileId file id
     * @return success response
     */
    @PostMapping("/{knowledgeFileId}/index")
    public Response<Void> index(@PathVariable Long knowledgeFileId) {
        knowledgeFileService.index(knowledgeFileId);
        return Response.success();
    }
}
