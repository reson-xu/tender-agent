package com.tender.agent.knowledgebase.core.parse.support;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.parser.DocumentParser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Selects a parser for a parse request.
 */
@Component
@RequiredArgsConstructor
public class DocumentParserRegistry {

    private final List<DocumentParser> parsers;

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
