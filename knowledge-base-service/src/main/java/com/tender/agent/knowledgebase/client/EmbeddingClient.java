package com.tender.agent.knowledgebase.client;

import java.util.List;

/**
 * Produces embeddings for knowledge content.
 */
public interface EmbeddingClient {

    /**
     * Embeds one text into a dense vector.
     *
     * @param text source text
     * @return dense vector
     */
    List<Float> embed(String text);
}
