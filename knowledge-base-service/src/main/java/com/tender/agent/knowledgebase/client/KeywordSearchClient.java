package com.tender.agent.knowledgebase.client;

import com.tender.agent.knowledgebase.model.dataobject.KnowledgeChunkDO;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Component;

/**
 * Performs simple keyword-based retrieval for local development.
 */
@Component
public class KeywordSearchClient {

    /**
     * Searches chunks with a lightweight lexical score.
     *
     * @param queryText query text
     * @param chunks candidate chunks
     * @param topK max result count
     * @return ranked hits
     */
    public List<SearchHit> search(String queryText, List<KnowledgeChunkDO> chunks, int topK) {
        String normalizedQuery = normalize(queryText);

        return chunks.stream()
            .map(chunk -> new SearchHit(
                chunk.getKnowledgeFileId(),
                chunk.getChunkNo(),
                chunk.getContent(),
                chunk.getPageNo(),
                score(normalizedQuery, chunk.getContent())
            ))
            .filter(hit -> hit.score() > 0D)
            .sorted(Comparator.comparing(SearchHit::score).reversed())
            .limit(topK)
            .toList();
    }

    private double score(String normalizedQuery, String content) {
        if (normalizedQuery.isBlank() || content == null || content.isBlank()) {
            return 0D;
        }

        String normalizedContent = normalize(content);
        double totalScore = 0D;

        if (normalizedContent.contains(normalizedQuery)) {
            totalScore += 1D;
        }

        String[] terms = normalizedQuery.split("\\s+");

        if (terms.length > 0) {
            double termScore = Arrays.stream(terms)
                .filter(term -> !term.isBlank())
                .distinct()
                .filter(normalizedContent::contains)
                .count();

            totalScore += termScore / terms.length;
        }

        if (totalScore > 0D) {
            return totalScore;
        }

        long overlapCount = normalizedQuery.chars()
            .distinct()
            .filter(character -> normalizedContent.indexOf(character) >= 0)
            .count();

        return (double) overlapCount / normalizedQuery.length();
    }

    private String normalize(String value) {
        return Objects.requireNonNullElse(value, "")
            .toLowerCase(Locale.ROOT)
            .trim();
    }

    /**
     * Represents one ranked search hit.
     *
     * @param knowledgeFileId source file id
     * @param chunkNo chunk number
     * @param content chunk content
     * @param pageNo source page
     * @param score lexical score
     */
    public record SearchHit(Long knowledgeFileId, Integer chunkNo, String content, Integer pageNo, Double score) {
    }
}
