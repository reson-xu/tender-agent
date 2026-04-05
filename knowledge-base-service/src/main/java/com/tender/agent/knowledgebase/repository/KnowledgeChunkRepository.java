package com.tender.agent.knowledgebase.repository;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeChunkDO;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/**
 * Stores parsed knowledge chunks in memory.
 */
@Repository
public class KnowledgeChunkRepository {

    private final ConcurrentMap<Long, KnowledgeChunkDO> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Saves all supplied chunks.
     *
     * @param chunks chunk list
     * @return saved chunks
     */
    public List<KnowledgeChunkDO> saveAll(List<KnowledgeChunkDO> chunks) {
        for (KnowledgeChunkDO chunk : chunks) {
            if (chunk.getId() == null) {
                chunk.setId(idGenerator.getAndIncrement());
            }

            storage.put(chunk.getId(), chunk);
        }

        return chunks;
    }

    /**
     * Deletes all chunks under one file.
     *
     * @param knowledgeFileId file id
     */
    public void deleteByKnowledgeFileId(Long knowledgeFileId) {
        storage.entrySet().removeIf(entry -> knowledgeFileId.equals(entry.getValue().getKnowledgeFileId()));
    }

    /**
     * Lists chunks for the supplied file ids.
     *
     * @param knowledgeFileIds file ids
     * @return chunk list
     */
    public List<KnowledgeChunkDO> findByKnowledgeFileIds(Collection<Long> knowledgeFileIds) {
        return storage.values().stream()
            .filter(chunk -> knowledgeFileIds.contains(chunk.getKnowledgeFileId()))
            .sorted(Comparator.comparing(KnowledgeChunkDO::getId))
            .toList();
    }
}
