package com.tender.agent.knowledgebase.client;

import java.util.List;

/**
 * Defines vector index operations.
 */
public interface VectorIndexClient {

    /**
     * Writes chunk vectors into the index.
     *
     * @param documents chunk documents
     */
    void upsert(List<VectorChunkDocument> documents);

    /**
     * Deletes chunk vectors under one file.
     *
     * @param knowledgeFileId knowledge file id
     */
    void deleteByKnowledgeFileId(Long knowledgeFileId);

    /**
     * Searches chunk vectors under one knowledge base.
     *
     * @param knowledgeBaseId knowledge base id
     * @param queryVector query vector
     * @param topK top-k size
     * @return ranked hits
     */
    List<VectorSearchHit> search(Long knowledgeBaseId, List<Float> queryVector, int topK);
}
