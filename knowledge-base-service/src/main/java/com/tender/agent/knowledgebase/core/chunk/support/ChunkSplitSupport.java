package com.tender.agent.knowledgebase.core.chunk.support;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkSlice;
import com.tender.agent.knowledgebase.core.parse.model.ParsedPage;
import java.util.ArrayList;
import java.util.List;

public final class ChunkSplitSupport {

    private ChunkSplitSupport() {
    }

    public static List<ParagraphBlock> paragraphBlocks(List<ParsedPage> pages) {
        List<ParagraphBlock> blocks = new ArrayList<>();
        for (ParsedPage page : pages) {
            String[] rawParagraphs = page.content().split("\\n\\s*\\n");
            for (String rawParagraph : rawParagraphs) {
                String paragraph = rawParagraph.trim();
                if (!paragraph.isBlank()) {
                    blocks.add(new ParagraphBlock(page.pageNo(), paragraph));
                }
            }
        }
        return blocks;
    }

    public static List<ChunkSlice> windowSlices(
        String text,
        int startChunkNo,
        Integer pageNo,
        int maxLength,
        int overlap
    ) {
        List<ChunkSlice> slices = new ArrayList<>();
        String normalizedText = text.trim();
        if (normalizedText.isBlank()) {
            return slices;
        }

        int index = 0;
        int chunkNo = startChunkNo;
        while (index < normalizedText.length()) {
            int end = Math.min(index + maxLength, normalizedText.length());
            String content = normalizedText.substring(index, end).trim();
            if (!content.isBlank()) {
                slices.add(new ChunkSlice(chunkNo++, content, pageNo, content.length()));
            }
            if (end == normalizedText.length()) {
                break;
            }
            index = Math.max(end - overlap, index + 1);
        }
        return slices;
    }

    public record ParagraphBlock(int pageNo, String content) {
    }
}
