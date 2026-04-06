package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeFilePayloadDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Persists raw knowledge file payloads.
 */
@Repository
public interface KnowledgeFilePayloadRepository extends JpaRepository<KnowledgeFilePayloadDO, Long> {
}
