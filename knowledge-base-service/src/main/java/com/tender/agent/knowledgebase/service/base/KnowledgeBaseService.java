package com.tender.agent.knowledgebase.service.base;

import com.tender.agent.framework.core.response.PageResult;
import com.tender.agent.knowledgebase.constant.KnowledgeBaseConstants;
import com.tender.agent.knowledgebase.enums.KnowledgeBaseStatus;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeBaseDO;
import com.tender.agent.knowledgebase.model.dto.CreateKnowledgeBaseDTO;
import com.tender.agent.knowledgebase.model.dto.KnowledgeBaseDTO;
import com.tender.agent.knowledgebase.repository.KnowledgeBaseRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/**
 * Handles knowledge base metadata operations.
 */
@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    /**
     * Creates one knowledge base.
     *
     * @param request create request
     * @return created knowledge base
     */
    public KnowledgeBaseDTO create(CreateKnowledgeBaseDTO request) {
        LocalDateTime now = LocalDateTime.now();

        KnowledgeBaseDO knowledgeBaseDO = KnowledgeBaseDO.builder()
            .name(request.name())
            .description(request.description())
            .status(KnowledgeBaseStatus.ENABLED)
            .createdAt(now)
            .updatedAt(now)
            .build();

        return toDTO(knowledgeBaseRepository.save(knowledgeBaseDO));
    }

    /**
     * Lists knowledge bases with database pagination.
     *
     * @param pageNo page number
     * @param pageSize page size
     * @return paged knowledge base data
     */
    public PageResult<KnowledgeBaseDTO> list(int pageNo, int pageSize) {
        int resolvedPageNo = pageNo > 0 ? pageNo : KnowledgeBaseConstants.DEFAULT_PAGE_NO;
        int resolvedPageSize = pageSize > 0 ? pageSize : KnowledgeBaseConstants.DEFAULT_PAGE_SIZE;

        Page<KnowledgeBaseDO> page = knowledgeBaseRepository.findAll(PageRequest.of(
            resolvedPageNo - 1,
            resolvedPageSize,
            Sort.by(Sort.Direction.ASC, "id")
        ));

        return PageResult.of(
            page.getContent().stream().map(this::toDTO).toList(),
            page.getTotalElements(),
            resolvedPageNo,
            resolvedPageSize
        );
    }

    private KnowledgeBaseDTO toDTO(KnowledgeBaseDO knowledgeBaseDO) {
        return new KnowledgeBaseDTO(
            knowledgeBaseDO.getId(),
            knowledgeBaseDO.getName(),
            knowledgeBaseDO.getDescription(),
            knowledgeBaseDO.getStatus()
        );
    }
}
