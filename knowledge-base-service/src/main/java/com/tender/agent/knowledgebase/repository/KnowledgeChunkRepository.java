package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeChunkDO;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Persists parsed knowledge chunks.
 */
@Repository
public interface KnowledgeChunkRepository extends JpaRepository<KnowledgeChunkDO, Long> {

    /**
     * Deletes all chunks under one file.
     *
     * @param knowledgeFileId knowledge file id
     */
    void deleteByKnowledgeFileId(Long knowledgeFileId);

    /**
     * Lists chunks for the supplied file ids.
     *
     * @param knowledgeFileIds file ids
     * @return chunk list
     */
    List<KnowledgeChunkDO> findByKnowledgeFileIdIn(Collection<Long> knowledgeFileIds);
}
