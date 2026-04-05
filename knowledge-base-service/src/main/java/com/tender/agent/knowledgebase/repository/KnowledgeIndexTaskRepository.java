package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeIndexTaskDO;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Persists index task metadata.
 */
@Repository
public interface KnowledgeIndexTaskRepository extends JpaRepository<KnowledgeIndexTaskDO, Long> {

    /**
     * Finds the latest task under one file.
     *
     * @param knowledgeFileId knowledge file id
     * @return optional task
     */
    Optional<KnowledgeIndexTaskDO> findFirstByKnowledgeFileIdOrderByIdDesc(Long knowledgeFileId);
}
