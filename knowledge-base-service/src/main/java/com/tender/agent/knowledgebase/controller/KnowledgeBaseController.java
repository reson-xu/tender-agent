package com.tender.agent.knowledgebase.controller;

import com.tender.agent.framework.core.response.PageResult;
import com.tender.agent.framework.core.response.Response;
import com.tender.agent.knowledgebase.model.dto.ApplyUploadTicketDTO;
import com.tender.agent.knowledgebase.model.dto.CreateKnowledgeBaseDTO;
import com.tender.agent.knowledgebase.model.dto.KnowledgeBaseDTO;
import com.tender.agent.knowledgebase.model.dto.KnowledgeFileDTO;
import com.tender.agent.knowledgebase.model.dto.UploadTicketDTO;
import com.tender.agent.knowledgebase.service.base.KnowledgeBaseService;
import com.tender.agent.knowledgebase.service.file.KnowledgeFileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes knowledge base and file metadata endpoints.
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/knowledge-bases")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;
    private final KnowledgeFileService knowledgeFileService;

    /**
     * Creates one knowledge base.
     *
     * @param request create request
     * @return created knowledge base
     */
    @PostMapping
    public Response<KnowledgeBaseDTO> create(@Valid @RequestBody CreateKnowledgeBaseDTO request) {
        return Response.success(knowledgeBaseService.create(request));
    }

    /**
     * Lists knowledge bases.
     *
     * @param pageNo page number
     * @param pageSize page size
     * @return paged knowledge bases
     */
    @GetMapping
    public Response<PageResult<KnowledgeBaseDTO>> list(
        @RequestParam(defaultValue = "1") @Min(1) int pageNo,
        @RequestParam(defaultValue = "10") @Min(1) int pageSize
    ) {
        return Response.success(knowledgeBaseService.list(pageNo, pageSize));
    }

    /**
     * Applies for one upload ticket.
     *
     * @param knowledgeBaseId knowledge base id
     * @param request upload ticket request
     * @return upload ticket
     */
    @PostMapping("/{knowledgeBaseId}/files/upload-ticket")
    public Response<UploadTicketDTO> applyUploadTicket(
        @PathVariable Long knowledgeBaseId,
        @Valid @RequestBody ApplyUploadTicketDTO request
    ) {
        return Response.success(knowledgeFileService.applyUploadTicket(knowledgeBaseId, request));
    }

    /**
     * Lists files under one knowledge base.
     *
     * @param knowledgeBaseId knowledge base id
     * @param pageNo page number
     * @param pageSize page size
     * @return paged file list
     */
    @GetMapping("/{knowledgeBaseId}/files")
    public Response<PageResult<KnowledgeFileDTO>> listFiles(
        @PathVariable Long knowledgeBaseId,
        @RequestParam(defaultValue = "1") @Min(1) int pageNo,
        @RequestParam(defaultValue = "10") @Min(1) int pageSize
    ) {
        return Response.success(knowledgeFileService.listFiles(knowledgeBaseId, pageNo, pageSize));
    }
}
