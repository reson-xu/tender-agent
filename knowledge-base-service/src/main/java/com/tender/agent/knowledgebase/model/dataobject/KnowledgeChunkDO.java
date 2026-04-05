package com.tender.agent.knowledgebase.model.dataobject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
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
@Entity
@Table(name = "knowledge_chunk")
public class KnowledgeChunkDO {

    /**
     * 分片主键。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属知识文件主键。
     */
    @Column(nullable = false)
    private Long knowledgeFileId;

    /**
     * 分片序号。
     */
    @Column(nullable = false)
    private Integer chunkNo;

    /**
     * 分片正文。
     */
    @Lob
    @Column(nullable = false)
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
