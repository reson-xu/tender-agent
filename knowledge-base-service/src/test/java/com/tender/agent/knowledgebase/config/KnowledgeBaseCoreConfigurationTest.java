package com.tender.agent.knowledgebase.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkOptions;
import com.tender.agent.knowledgebase.core.ingest.model.IngestRequest;
import com.tender.agent.knowledgebase.core.ingest.model.IngestResult;
import com.tender.agent.knowledgebase.service.ingest.KnowledgeIngestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class KnowledgeBaseCoreConfigurationTest {

    @Autowired
    private KnowledgeIngestService knowledgeIngestService;

    @Test
    void shouldInjectCoreIngestService() {
        assertNotNull(knowledgeIngestService);
    }

    @Test
    void shouldIngestDocumentThroughSpringService() {
        IngestResult ingestResult = knowledgeIngestService.ingest(new IngestRequest(
            com.tender.agent.knowledgebase.core.parse.model.ParseRequest.fromText(
                "sample.txt",
                "text/plain",
                "alpha\n\nbeta"
            ),
            new ChunkOptions(ChunkMode.PARAGRAPH, 10, 0)
        ));

        assertEquals(2, ingestResult.chunkResult().slices().size());
        assertEquals("alpha", ingestResult.chunkResult().slices().getFirst().content());
    }
}
