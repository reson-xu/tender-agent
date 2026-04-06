package com.tender.agent.knowledgebase.core.chunk.strategy;

import com.tender.agent.knowledgebase.core.chunk.model.ChunkContext;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkMode;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkResult;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkSlice;
import com.tender.agent.knowledgebase.core.chunk.support.ChunkSplitSupport;
import com.tender.agent.knowledgebase.core.parse.model.ParsedPage;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Chunks a document with a fixed-size window.
 */
@Component
public class FixedWindowChunkStrategy implements ChunkStrategy {

    @Override
    public ChunkMode mode() {
        return ChunkMode.FIXED_WINDOW;
    }

    @Override
    public ChunkResult chunk(ChunkContext context) {
        List<ChunkSlice> slices = new ArrayList<>();
        int chunkNo = 1;
        for (ParsedPage page : context.parsedDocument().pages()) {
            List<ChunkSlice> pageSlices = ChunkSplitSupport.windowSlices(
                page.content(),
                chunkNo,
                page.pageNo(),
                context.options().maxLength(),
                context.options().overlap()
            );
            slices.addAll(pageSlices);
            chunkNo += pageSlices.size();
        }
        return new ChunkResult(slices);
    }
}
