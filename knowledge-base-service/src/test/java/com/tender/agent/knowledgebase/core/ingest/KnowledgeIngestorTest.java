package com.tender.agent.knowledgebase.core.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkOptions;
import com.tender.agent.knowledgebase.core.chunk.strategy.FixedWindowChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.HybridChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.strategy.ParagraphChunkStrategy;
import com.tender.agent.knowledgebase.core.chunk.support.ChunkStrategyRegistry;
import com.tender.agent.knowledgebase.core.ingest.model.IngestRequest;
import com.tender.agent.knowledgebase.core.ingest.model.IngestResult;
import com.tender.agent.knowledgebase.core.ingest.pipeline.KnowledgeIngestor;
import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.parser.TikaDocumentParser;
import com.tender.agent.knowledgebase.core.parse.support.DocumentParserRegistry;
import java.util.List;
import org.apache.tika.Tika;
import org.junit.jupiter.api.Test;

class KnowledgeIngestorTest {

    private final KnowledgeIngestor knowledgeIngestor = new KnowledgeIngestor(
        new DocumentParserRegistry(List.of(new TikaDocumentParser(new Tika()))),
        new ChunkStrategyRegistry(List.of(
            new ParagraphChunkStrategy(),
            new FixedWindowChunkStrategy(),
            new HybridChunkStrategy()
        ))
    );

    @Test
    void shouldRunParseAndChunkPipeline() {
        IngestResult ingestResult = knowledgeIngestor.ingest(new IngestRequest(
            ParseRequest.fromText("sample.txt", "text/plain", "alpha\n\nbeta"),
            new ChunkOptions(ChunkMode.PARAGRAPH, 10, 0)
        ));

        assertEquals("sample.txt", ingestResult.parsedDocument().documentName());
        assertEquals(2, ingestResult.chunkResult().slices().size());
        assertEquals("alpha", ingestResult.chunkResult().slices().getFirst().content());
    }
}
