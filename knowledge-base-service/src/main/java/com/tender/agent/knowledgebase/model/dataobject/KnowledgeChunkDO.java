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

    /**
     * 分片主键。
     */
    private Long id;

    /**
     * 所属知识文件主键。
     */
    private Long knowledgeFileId;

    /**
     * 分片序号。
     */
    private Integer chunkNo;

    /**
     * 分片正文。
     */
    private String content;

    /**
     * 来源页码。
     */
    private Integer pageNo;

    /**
     * 预估 token 数量。
     */
    private Integer tokenCount;
}
