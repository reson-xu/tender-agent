package com.tender.agent.knowledgebase.core.chunk.strategy;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;

/**
 * Defines one chunking strategy implementation.
 */
public interface ChunkStrategy {

    /**
     * Returns the mode handled by this strategy.
     *
     * @return supported mode
     */
    ChunkMode mode();

    /**
     * Chunks a parsed document.
     *
     * @param context chunk context
     * @return chunk result
     */
    ChunkResult chunk(ChunkContext context);
}
