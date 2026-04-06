package com.tender.agent.knowledgebase.client;

import com.tender.agent.knowledgebase.config.KnowledgeBaseVectorProperties;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Produces deterministic local embeddings.
 */
@Component
@RequiredArgsConstructor
public class HashEmbeddingClient implements EmbeddingClient {

    private final KnowledgeBaseVectorProperties vectorProperties;

    @Override
    public List<Float> embed(String text) {
        int dimension = vectorProperties.getDimension();
        float[] values = new float[dimension];

        String normalizedText = text == null ? "" : text.strip();

        for (int index = 0; index < normalizedText.length(); index++) {
            char character = normalizedText.charAt(index);
            int bucket = Math.floorMod((character * 31) + index, dimension);
            values[bucket] += 1.0F;
        }

        float norm = 0.0F;

        for (float value : values) {
            norm += value * value;
        }

        float divisor = norm > 0.0F ? (float) Math.sqrt(norm) : 1.0F;
        List<Float> embedding = new ArrayList<>(dimension);

        for (float value : values) {
            embedding.add(value / divisor);
        }

        return embedding;
    }
}
