package com.tender.agent.knowledgebase.core.chunk.strategy;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkSlice;
import com.tender.agent.knowledgebase.core.chunk.support.ChunkSplitSupport;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Chunks a document by paragraph boundaries.
 */
@Component
public class ParagraphChunkStrategy implements ChunkStrategy {

    @Override
    public ChunkMode mode() {
        return ChunkMode.PARAGRAPH;
    }

    @Override
    public ChunkResult chunk(ChunkContext context) {
        List<ChunkSlice> slices = new ArrayList<>();
        int chunkNo = 1;
        for (ChunkSplitSupport.ParagraphBlock block :
            ChunkSplitSupport.paragraphBlocks(context.parsedDocument().pages())) {
            slices.add(new ChunkSlice(chunkNo++, block.content(), block.pageNo(), block.content().length()));
        }
        return new ChunkResult(slices);
    }
}
