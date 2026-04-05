package com.tender.agent.knowledgebase.config;

import com.tender.agent.knowledgebase.core.chunk.strategy.ChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.FixedWindowChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.HybridChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.ParagraphChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.support.ChunkStrategyRegistry;
import com.tender.agent.knowledgebase.core.ingest.pipeline.KnowledgeIngestor;
import com.tender.agent.knowledgebase.core.parse.parser.DocumentParser;
import com.tender.agent.knowledgebase.core.parse.parser.TikaDocumentParser;
import com.tender.agent.knowledgebase.core.parse.support.DocumentParserRegistry;
import java.util.List;
import org.apache.tika.Tika;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers the core parse, chunk, and ingest beans.
 */
@Configuration(proxyBeanMethods = false)
public class KnowledgeBaseCoreConfiguration {

    @Bean
    public Tika tika() {
        return new Tika();
    }

    @Bean
    public DocumentParser tikaDocumentParser(Tika tika) {
        return new TikaDocumentParser(tika);
    }

    @Bean
    public DocumentParserRegistry documentParserRegistry(List<DocumentParser> parsers) {
        return new DocumentParserRegistry(parsers);
    }

    @Bean
    public ChunkStrategy paragraphChunkStrategy() {
        return new ParagraphChunkStrategy();
    }

    @Bean
    public ChunkStrategy fixedWindowChunkStrategy() {
        return new FixedWindowChunkStrategy();
    }

    @Bean
    public ChunkStrategy hybridChunkStrategy() {
        return new HybridChunkStrategy();
    }

    @Bean
    public ChunkStrategyRegistry chunkStrategyRegistry(List<ChunkStrategy> strategies) {
        return new ChunkStrategyRegistry(strategies);
    }

    @Bean
    public KnowledgeIngestor knowledgeIngestor(
        DocumentParserRegistry documentParserRegistry,
        ChunkStrategyRegistry chunkStrategyRegistry
    ) {
        return new KnowledgeIngestor(documentParserRegistry, chunkStrategyRegistry);
    }
}
