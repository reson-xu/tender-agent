package com.tender.agent.knowledgebase.constant;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;

/**
 * Defines local defaults for the knowledge base service.
 */
public final class KnowledgeBaseConstants {

    public static final String DEFAULT_STORAGE_BUCKET = "knowledge-base";
    public static final String DEFAULT_UPLOAD_URL_PREFIX = "memory://knowledge-base/";
    public static final ChunkMode DEFAULT_CHUNK_MODE = ChunkMode.HYBRID;
    public static final int DEFAULT_CHUNK_MAX_LENGTH = 800;
    public static final int DEFAULT_CHUNK_OVERLAP = 100;
    public static final int DEFAULT_PAGE_NO = 1;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int DEFAULT_TOP_K = 5;

    private KnowledgeBaseConstants() {
    }
}
