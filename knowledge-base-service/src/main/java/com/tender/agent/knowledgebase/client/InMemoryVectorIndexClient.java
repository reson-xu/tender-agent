package com.tender.agent.knowledgebase.client;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Stores vectors in memory for tests.
 */
@Component
@ConditionalOnProperty(prefix = "knowledge-base.vector", name = "backend", havingValue = "memory")
public class InMemoryVectorIndexClient implements VectorIndexClient {

    private final Map<Long, VectorChunkDocument> storage = new ConcurrentHashMap<>();

    @Override
    public void upsert(List<VectorChunkDocument> documents) {
        for (VectorChunkDocument document : documents) {
            storage.put(document.chunkId(), document);
        }
    }

    @Override
    public void deleteByKnowledgeFileId(Long knowledgeFileId) {
        storage.entrySet().removeIf(entry -> knowledgeFileId.equals(entry.getValue().knowledgeFileId()));
    }

    @Override
    public List<VectorSearchHit> search(Long knowledgeBaseId, List<Float> queryVector, int topK) {
        return storage.values().stream()
            .filter(document -> knowledgeBaseId.equals(document.knowledgeBaseId()))
            .map(document -> new VectorSearchHit(
                document.knowledgeFileId(),
                document.chunkNo(),
                document.content(),
                document.pageNo(),
                cosineSimilarity(queryVector, document.embedding())
            ))
            .sorted(Comparator.comparing(VectorSearchHit::score).reversed())
            .limit(topK)
            .toList();
    }

    private double cosineSimilarity(List<Float> left, List<Float> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0D;
        }

        double numerator = 0.0D;
        double leftNorm = 0.0D;
        double rightNorm = 0.0D;

        for (int index = 0; index < Math.min(left.size(), right.size()); index++) {
            double leftValue = left.get(index);
            double rightValue = right.get(index);

            numerator += leftValue * rightValue;
            leftNorm += leftValue * leftValue;
            rightNorm += rightValue * rightValue;
        }

        if (leftNorm == 0.0D || rightNorm == 0.0D) {
            return 0.0D;
        }

        return numerator / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }
}
