package com.tender.agent.knowledgebase.service.ingest;

import com.tender.agent.knowledgebase.core.ingest.model.IngestRequest;
import com.tender.agent.knowledgebase.core.ingest.model.IngestResult;
import com.tender.agent.knowledgebase.core.ingest.pipeline.KnowledgeIngestor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Exposes the core ingest pipeline to Spring services.
 */
@Service
@RequiredArgsConstructor
public class KnowledgeIngestService {

    private final KnowledgeIngestor knowledgeIngestor;

    /**
     * Parses and chunks one document.
     *
     * @param request ingest request
     * @return ingest result
     */
    public IngestResult ingest(IngestRequest request) {
        return knowledgeIngestor.ingest(request);
    }
}
