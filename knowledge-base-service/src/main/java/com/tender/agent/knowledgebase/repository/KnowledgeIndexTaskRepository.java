package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeIndexTaskDO;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * Stores index task metadata in memory.
 */
@Repository
public class KnowledgeIndexTaskRepository {

    private final ConcurrentMap<Long, KnowledgeIndexTaskDO> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Saves one index task object.
     *
     * @param knowledgeIndexTaskDO task data
     * @return saved task
     */
    public KnowledgeIndexTaskDO save(KnowledgeIndexTaskDO knowledgeIndexTaskDO) {
        if (knowledgeIndexTaskDO.getId() == null) {
            knowledgeIndexTaskDO.setId(idGenerator.getAndIncrement());
        }

        storage.put(knowledgeIndexTaskDO.getId(), knowledgeIndexTaskDO);

        return knowledgeIndexTaskDO;
    }

    /**
     * Finds the latest task under one file.
     *
     * @param knowledgeFileId file id
     * @return optional task
     */
    public Optional<KnowledgeIndexTaskDO> findLatestByKnowledgeFileId(Long knowledgeFileId) {
        return storage.values().stream()
            .filter(task -> knowledgeFileId.equals(task.getKnowledgeFileId()))
            .max(Comparator.comparing(KnowledgeIndexTaskDO::getId));
    }

    /**
     * Lists all index tasks.
     *
     * @return task list
     */
    public List<KnowledgeIndexTaskDO> findAll() {
        return storage.values().stream()
            .sorted(Comparator.comparing(KnowledgeIndexTaskDO::getId))
            .toList();
    }
}
