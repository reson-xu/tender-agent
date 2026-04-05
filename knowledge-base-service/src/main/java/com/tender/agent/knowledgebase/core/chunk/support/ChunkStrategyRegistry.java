package com.tender.agent.knowledgebase.core.chunk.support;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.chunk.strategy.ChunkStrategy;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Selects a chunking strategy for a requested mode.
 */
public class ChunkStrategyRegistry {

    private final Map<ChunkMode, ChunkStrategy> strategies;

    public ChunkStrategyRegistry(List<ChunkStrategy> strategies) {
        Objects.requireNonNull(strategies, "strategies must not be null");
        this.strategies = new EnumMap<>(ChunkMode.class);
        for (ChunkStrategy strategy : strategies) {
            this.strategies.put(strategy.mode(), strategy);
        }
    }

    /**
     * Chunks a document with the configured mode strategy.
     *
     * @param context chunk context
     * @return chunk result
     */
    public ChunkResult chunk(ChunkContext context) {
        ChunkStrategy strategy = strategies.get(context.options().mode());
        if (strategy == null) {
            throw new IllegalArgumentException("No chunk strategy available for mode: " + context.options().mode());
        }
        return strategy.chunk(context);
    }
}
