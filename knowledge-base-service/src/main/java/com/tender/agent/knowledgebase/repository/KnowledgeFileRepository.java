package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.enums.KnowledgeFileIndexStatus;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeFileDO;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Persists knowledge file metadata.
 */
@Repository
public interface KnowledgeFileRepository extends JpaRepository<KnowledgeFileDO, Long> {

    /**
     * Pages files under one knowledge base.
     *
     * @param knowledgeBaseId knowledge base id
     * @param pageable page request
     * @return paged file data
     */
    Page<KnowledgeFileDO> findByKnowledgeBaseId(Long knowledgeBaseId, Pageable pageable);

    /**
     * Lists files under one knowledge base and status.
     *
     * @param knowledgeBaseId knowledge base id
     * @param indexStatus file index status
     * @return matched files
     */
    List<KnowledgeFileDO> findByKnowledgeBaseIdAndIndexStatus(Long knowledgeBaseId, KnowledgeFileIndexStatus indexStatus);

    /**
     * Lists files by ids.
     *
     * @param ids file ids
     * @return matched files
     */
    List<KnowledgeFileDO> findByIdIn(Collection<Long> ids);
}
