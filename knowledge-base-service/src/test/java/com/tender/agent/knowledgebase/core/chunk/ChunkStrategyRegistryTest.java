package com.tender.agent.knowledgebase.core.chunk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkOptions;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.chunk.strategy.FixedWindowChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.HybridChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.ParagraphChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.support.ChunkStrategyRegistry;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.model.ParsedPage;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChunkStrategyRegistryTest {

    private final ChunkStrategyRegistry registry = new ChunkStrategyRegistry(
        List.of(new ParagraphChunkStrategy(), new FixedWindowChunkStrategy(), new HybridChunkStrategy())
    );

    @Test
    void shouldChunkByParagraphMode() {
        ChunkResult result = registry.chunk(new ChunkContext(
            new ParsedDocument("sample.txt", "text/plain", List.of(
                new ParsedPage(1, "para-1\n\npara-2")
            )),
            new ChunkOptions(ChunkMode.PARAGRAPH, 20, 0)
        ));

        assertEquals(2, result.slices().size());
        assertEquals("para-1", result.slices().getFirst().content());
        assertEquals("para-2", result.slices().get(1).content());
    }

    @Test
    void shouldChunkByHybridModeWhenParagraphIsTooLong() {
        ChunkResult result = registry.chunk(new ChunkContext(
            new ParsedDocument("sample.txt", "text/plain", List.of(
                new ParsedPage(1, "abcdefghij")
            )),
            new ChunkOptions(ChunkMode.HYBRID, 4, 1)
        ));

        assertEquals(3, result.slices().size());
        assertEquals("abcd", result.slices().getFirst().content());
        assertEquals("defg", result.slices().get(1).content());
        assertEquals("ghij", result.slices().get(2).content());
    }
}
