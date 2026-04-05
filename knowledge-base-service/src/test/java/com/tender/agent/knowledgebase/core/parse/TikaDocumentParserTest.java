package com.tender.agent.knowledgebase.core.parse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.parser.TikaDocumentParser;
import org.apache.tika.Tika;
import org.junit.jupiter.api.Test;

class TikaDocumentParserTest {

    private final TikaDocumentParser parser = new TikaDocumentParser(new Tika());

    @Test
    void shouldParsePlainTextIntoSinglePage() {
        ParsedDocument parsedDocument = parser.parse(
            ParseRequest.fromText("sample.txt", "text/plain", "line-1\r\n\r\nline-2")
        );

        assertEquals("sample.txt", parsedDocument.documentName());
        assertEquals(1, parsedDocument.pages().size());
        assertEquals("line-1\n\nline-2", parsedDocument.pages().getFirst().content());
    }

    @Test
    void shouldSupportBinaryContentForMarkdown() {
        assertTrue(parser.supports(ParseRequest.fromText("sample.md", "text/markdown", "hello")));
    }
}
