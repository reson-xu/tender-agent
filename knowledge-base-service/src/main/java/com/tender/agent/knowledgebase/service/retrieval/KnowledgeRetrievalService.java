package com.tender.agent.knowledgebase.service.retrieval;

import com.tender.agent.framework.core.exception.BizException;
import com.tender.agent.knowledgebase.client.KeywordSearchClient;
import com.tender.agent.knowledgebase.constant.KnowledgeBaseConstants;
import com.tender.agent.knowledgebase.enums.KnowledgeBaseErrorCode;
import com.tender.agent.knowledgebase.enums.KnowledgeFileIndexStatus;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeFileDO;
import com.tender.agent.knowledgebase.model.dto.RetrievalResultDTO;
import com.tender.agent.knowledgebase.model.dto.RetrievalSearchDTO;
import com.tender.agent.knowledgebase.repository.KnowledgeBaseRepository;
import com.tender.agent.knowledgebase.repository.KnowledgeChunkRepository;
import com.tender.agent.knowledgebase.repository.KnowledgeFileRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Handles knowledge retrieval queries.
 */
@Service
@RequiredArgsConstructor
public class KnowledgeRetrievalService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;
    private final KnowledgeFileRepository knowledgeFileRepository;
    private final KnowledgeChunkRepository knowledgeChunkRepository;
    private final KeywordSearchClient keywordSearchClient;

    /**
     * Searches indexed chunks under one knowledge base.
     *
     * @param request search request
     * @return retrieval result list
     */
    public List<RetrievalResultDTO> search(RetrievalSearchDTO request) {
        if (knowledgeBaseRepository.findById(request.knowledgeBaseId()).isEmpty()) {
            throw new BizException(KnowledgeBaseErrorCode.KNOWLEDGE_BASE_NOT_FOUND);
        }

        List<KnowledgeFileDO> knowledgeFiles = knowledgeFileRepository.findByKnowledgeBaseId(request.knowledgeBaseId())
            .stream()
            .filter(file -> file.getIndexStatus() == KnowledgeFileIndexStatus.SUCCESS)
            .toList();

        if (knowledgeFiles.isEmpty()) {
            return List.of();
        }

        Map<Long, KnowledgeFileDO> fileMap = knowledgeFiles.stream()
            .collect(Collectors.toMap(KnowledgeFileDO::getId, Function.identity()));

        int resolvedTopK = request.topK() != null ? request.topK() : KnowledgeBaseConstants.DEFAULT_TOP_K;

        return keywordSearchClient.search(
                request.queryText(),
                knowledgeChunkRepository.findByKnowledgeFileIds(fileMap.keySet()),
                resolvedTopK
            )
            .stream()
            .map(hit -> new RetrievalResultDTO(
                hit.knowledgeFileId(),
                fileMap.get(hit.knowledgeFileId()).getFileName(),
                hit.chunkNo(),
                hit.content(),
                hit.pageNo(),
                hit.score()
            ))
            .toList();
    }
}
