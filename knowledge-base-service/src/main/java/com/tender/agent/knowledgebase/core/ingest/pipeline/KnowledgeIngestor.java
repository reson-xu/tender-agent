package com.tender.agent.knowledgebase.core.ingest.pipeline;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.chunk.support.ChunkStrategyRegistry;
import com.tender.agent.knowledgebase.core.ingest.model.IngestRequest;
import com.tender.agent.knowledgebase.core.ingest.model.IngestResult;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.support.DocumentParserRegistry;
import java.util.Objects;

/**
 * Runs the core ingest pipeline of parse and chunk.
 */
public class KnowledgeIngestor {

    private final DocumentParserRegistry documentParserRegistry;
    private final ChunkStrategyRegistry chunkStrategyRegistry;

    public KnowledgeIngestor(
        DocumentParserRegistry documentParserRegistry,
        ChunkStrategyRegistry chunkStrategyRegistry
    ) {
        this.documentParserRegistry = Objects.requireNonNull(
            documentParserRegistry,
            "documentParserRegistry must not be null"
        );
        this.chunkStrategyRegistry = Objects.requireNonNull(
            chunkStrategyRegistry,
            "chunkStrategyRegistry must not be null"
        );
    }

    /**
     * Parses and chunks a document request.
     *
     * @param request ingest request
     * @return ingest result
     */
    public IngestResult ingest(IngestRequest request) {
        ParsedDocument parsedDocument = documentParserRegistry.parse(request.parseRequest());
        ChunkResult chunkResult = chunkStrategyRegistry.chunk(
            new ChunkContext(parsedDocument, request.chunkOptions())
        );
        return new IngestResult(parsedDocument, chunkResult);
    }
}
