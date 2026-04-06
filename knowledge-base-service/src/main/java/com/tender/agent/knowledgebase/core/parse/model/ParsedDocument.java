package com.tender.agent.knowledgebase.core.parse.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a parsed document ready for chunking.
 *
 * @param documentName document name
 * @param contentType document content type
 * @param pages parsed pages
 */
public record ParsedDocument(String documentName, String contentType, List<ParsedPage> pages) {

    public ParsedDocument {
        Objects.requireNonNull(documentName, "documentName must not be null");
        Objects.requireNonNull(pages, "pages must not be null");
        pages = List.copyOf(pages);
    }

    /**
     * Returns the merged text from all pages.
     *
     * @return merged document text
     */
    public String fullText() {
        return pages.stream()
            .map(ParsedPage::content)
            .filter(Objects::nonNull)
            .filter(text -> !text.isBlank())
            .reduce((left, right) -> left + System.lineSeparator() + right)
            .orElse("");
    }
}
