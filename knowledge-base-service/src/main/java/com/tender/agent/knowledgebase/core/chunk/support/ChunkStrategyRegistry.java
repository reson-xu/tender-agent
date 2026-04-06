package com.tender.agent.knowledgebase.core.chunk.support;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.chunk.strategy.ChunkStrategy;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Selects a chunking strategy for a requested mode.
 */
@Component
@RequiredArgsConstructor
public class ChunkStrategyRegistry {

    private final List<ChunkStrategy> strategies;

    /**
     * Chunks a document with the configured mode strategy.
     *
     * @param context chunk context
     * @return chunk result
     */
    public ChunkResult chunk(ChunkContext context) {
        return strategies.stream()
            .filter(strategy -> strategy.mode() == context.options().mode())
            .findFirst()
            .orElseThrow(
                () -> new IllegalArgumentException(
                    "No chunk strategy available for mode: " + context.options().mode()
                )
            )
            .chunk(context);
    }
}
