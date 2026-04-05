package com.tender.agent.knowledgebase.core.parse.parser;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;

/**
 * Parses raw document content into a normalized document model.
 */
public interface DocumentParser {

    /**
     * Returns whether this parser supports the supplied request.
     *
     * @param request parse request
     * @return true when the parser can handle the request
     */
    boolean supports(ParseRequest request);

    /**
     * Parses raw content into a normalized document.
     *
     * @param request parse request
     * @return parsed document
     */
    ParsedDocument parse(ParseRequest request);
}
