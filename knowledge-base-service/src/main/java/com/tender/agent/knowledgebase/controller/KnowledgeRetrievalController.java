package com.tender.agent.knowledgebase.controller;

import com.tender.agent.framework.core.response.Response;
import com.tender.agent.knowledgebase.model.dto.RetrievalResultDTO;
import com.tender.agent.knowledgebase.model.dto.RetrievalSearchDTO;
import com.tender.agent.knowledgebase.service.retrieval.KnowledgeRetrievalService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes knowledge retrieval endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/knowledge/retrieval")
public class KnowledgeRetrievalController {

    private final KnowledgeRetrievalService knowledgeRetrievalService;

    /**
     * Searches one knowledge base.
     *
     * @param request search request
     * @return retrieval result list
     */
    @PostMapping("/search")
    public Response<List<RetrievalResultDTO>> search(@Valid @RequestBody RetrievalSearchDTO request) {
        return Response.success(knowledgeRetrievalService.search(request));
    }
}
