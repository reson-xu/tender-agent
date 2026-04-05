package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeBaseDO;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * Stores knowledge base metadata in memory.
 */
@Repository
public class KnowledgeBaseRepository {

    private final ConcurrentMap<Long, KnowledgeBaseDO> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Saves one knowledge base object.
     *
     * @param knowledgeBaseDO knowledge base data
     * @return saved object
     */
    public KnowledgeBaseDO save(KnowledgeBaseDO knowledgeBaseDO) {
        if (knowledgeBaseDO.getId() == null) {
            knowledgeBaseDO.setId(idGenerator.getAndIncrement());
        }

        storage.put(knowledgeBaseDO.getId(), knowledgeBaseDO);

        return knowledgeBaseDO;
    }

    /**
     * Finds one knowledge base by id.
     *
     * @param id knowledge base id
     * @return optional knowledge base
     */
    public Optional<KnowledgeBaseDO> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Lists all knowledge bases ordered by id.
     *
     * @return knowledge base list
     */
    public List<KnowledgeBaseDO> findAll() {
        return storage.values().stream()
            .sorted(Comparator.comparing(KnowledgeBaseDO::getId))
            .toList();
    }
}
