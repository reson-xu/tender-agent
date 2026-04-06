package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeBaseDO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Persists knowledge base metadata.
 */
@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBaseDO, Long> {
}
