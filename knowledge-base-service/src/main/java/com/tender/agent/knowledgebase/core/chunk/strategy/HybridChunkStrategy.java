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
 * Chunks by paragraph first and falls back to window slices for long paragraphs.
 */
@Component
public class HybridChunkStrategy implements ChunkStrategy {

    @Override
    public ChunkMode mode() {
        return ChunkMode.HYBRID;
    }

    @Override
    public ChunkResult chunk(ChunkContext context) {
        List<ChunkSlice> slices = new ArrayList<>();
        int chunkNo = 1;
        for (ChunkSplitSupport.ParagraphBlock block :
            ChunkSplitSupport.paragraphBlocks(context.parsedDocument().pages())) {
            if (block.content().length() <= context.options().maxLength()) {
                slices.add(new ChunkSlice(chunkNo++, block.content(), block.pageNo(), block.content().length()));
                continue;
            }
            List<ChunkSlice> splitSlices = ChunkSplitSupport.windowSlices(
                block.content(),
                chunkNo,
                block.pageNo(),
                context.options().maxLength(),
                context.options().overlap()
            );
            slices.addAll(splitSlices);
            chunkNo += splitSlices.size();
        }
        return new ChunkResult(slices);
    }
}
