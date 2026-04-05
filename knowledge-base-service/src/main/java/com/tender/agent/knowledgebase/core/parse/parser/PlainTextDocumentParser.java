package com.tender.agent.knowledgebase.core.parse.parser;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.model.ParsedPage;
import java.util.List;

/**
 * Parses plain text content into a single-page document.
 */
public class PlainTextDocumentParser implements DocumentParser {

    @Override
    public boolean supports(ParseRequest request) {
        return request.contentType() == null
            || request.contentType().isBlank()
            || request.contentType().startsWith("text/");
    }

    @Override
    public ParsedDocument parse(ParseRequest request) {
        String normalizedContent = request.content().replace("\r\n", "\n").trim();
        List<ParsedPage> pages = normalizedContent.isBlank()
            ? List.of()
            : List.of(new ParsedPage(1, normalizedContent));
        return new ParsedDocument(request.documentName(), request.contentType(), pages);
    }
}
