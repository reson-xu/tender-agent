package com.tender.agent.knowledgebase.core.parse.model;

/**
 * Represents a parsed document page.
 *
 * @param pageNo page number
 * @param content parsed page content
 */
public record ParsedPage(int pageNo, String content) {
}
