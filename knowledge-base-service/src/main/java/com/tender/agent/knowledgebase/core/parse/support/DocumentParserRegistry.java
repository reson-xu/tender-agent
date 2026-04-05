package com.tender.agent.knowledgebase.core.parse.support;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.parser.DocumentParser;
import java.util.List;
import java.util.Objects;

/**
 * Selects a parser for a parse request.
 */
public class DocumentParserRegistry {

    private final List<DocumentParser> parsers;

    public DocumentParserRegistry(List<DocumentParser> parsers) {
        this.parsers = List.copyOf(Objects.requireNonNull(parsers, "parsers must not be null"));
    }

    /**
     * Parses a request with the first matching parser.
     *
     * @param request parse request
     * @return parsed document
     */
    public ParsedDocument parse(ParseRequest request) {
        return parsers.stream()
            .filter(parser -> parser.supports(request))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("No document parser available for content type"))
            .parse(request);
    }
}
