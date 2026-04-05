package com.tender.agent.knowledgebase.model.dataobject;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stores the persisted text chunk metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeChunkDO {

    private Long id;
    private Long knowledgeFileId;
    private Integer chunkNo;
    private String content;
    private Integer pageNo;
    private Integer tokenCount;
}
