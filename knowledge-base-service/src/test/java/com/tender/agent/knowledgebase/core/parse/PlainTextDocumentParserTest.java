package com.tender.agent.knowledgebase.core.parse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.parser.PlainTextDocumentParser;
import org.junit.jupiter.api.Test;

class PlainTextDocumentParserTest {

    private final PlainTextDocumentParser parser = new PlainTextDocumentParser();

    @Test
    void shouldParsePlainTextIntoSinglePage() {
        ParsedDocument parsedDocument = parser.parse(
            new ParseRequest("sample.txt", "text/plain", "line-1\r\n\r\nline-2")
        );

        assertEquals("sample.txt", parsedDocument.documentName());
        assertEquals(1, parsedDocument.pages().size());
        assertEquals("line-1\n\nline-2", parsedDocument.pages().getFirst().content());
    }

    @Test
    void shouldSupportGenericTextContentType() {
        assertTrue(parser.supports(new ParseRequest("sample.md", "text/markdown", "hello")));
    }
}
