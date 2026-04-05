package com.tender.agent.knowledgebase.core.parse.parser;

import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.core.parse.model.ParsedDocument;
import com.tender.agent.knowledgebase.core.parse.model.ParsedPage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;

/**
 * Parses common document formats into normalized text with Apache Tika.
 */
public class TikaDocumentParser implements DocumentParser {

    private final Tika tika;

    public TikaDocumentParser() {
        this(new Tika());
    }

    public TikaDocumentParser(Tika tika) {
        this.tika = tika;
    }

    @Override
    public boolean supports(ParseRequest request) {
        return request.content().length > 0;
    }

    @Override
    public ParsedDocument parse(ParseRequest request) {
        Metadata metadata = new Metadata();
        metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, request.documentName());
        if (request.contentType() != null && !request.contentType().isBlank()) {
            metadata.set(Metadata.CONTENT_TYPE, request.contentType());
        }

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(request.content())) {
            String content = tika.parseToString(inputStream, metadata)
                .replace("\r\n", "\n")
                .trim();
            List<ParsedPage> pages = content.isBlank()
                ? List.of()
                : List.of(new ParsedPage(1, content));
            return new ParsedDocument(request.documentName(), request.contentType(), pages);
        } catch (IOException | TikaException exception) {
            throw new IllegalStateException("Failed to parse document: " + request.documentName(), exception);
        }
    }
}
