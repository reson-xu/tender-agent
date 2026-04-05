package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeFileDO;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * Stores knowledge file metadata in memory.
 */
@Repository
public class KnowledgeFileRepository {

    private final ConcurrentMap<Long, KnowledgeFileDO> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Saves one knowledge file object.
     *
     * @param knowledgeFileDO knowledge file data
     * @return saved object
     */
    public KnowledgeFileDO save(KnowledgeFileDO knowledgeFileDO) {
        if (knowledgeFileDO.getId() == null) {
            knowledgeFileDO.setId(idGenerator.getAndIncrement());
        }

        storage.put(knowledgeFileDO.getId(), knowledgeFileDO);

        return knowledgeFileDO;
    }

    /**
     * Finds one knowledge file by id.
     *
     * @param id file id
     * @return optional file
     */
    public Optional<KnowledgeFileDO> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Lists all files under one knowledge base.
     *
     * @param knowledgeBaseId knowledge base id
     * @return file list
     */
    public List<KnowledgeFileDO> findByKnowledgeBaseId(Long knowledgeBaseId) {
        return storage.values().stream()
            .filter(file -> knowledgeBaseId.equals(file.getKnowledgeBaseId()))
            .sorted(Comparator.comparing(KnowledgeFileDO::getId))
            .toList();
    }
}
