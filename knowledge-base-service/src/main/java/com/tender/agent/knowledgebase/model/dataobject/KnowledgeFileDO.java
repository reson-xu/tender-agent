package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeFileIndexStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stores the persisted knowledge file metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeFileDO {

    /**
     * 文件主键。
     */
    private Long id;

    /**
     * 所属知识库主键。
     */
    private Long knowledgeBaseId;

    /**
     * 文件名。
     */
    private String fileName;

    /**
     * 文件内容类型。
     */
    private String contentType;

    /**
     * 文件大小，单位为字节。
     */
    private Long fileSize;

    /**
     * 对象存储桶名称。
     */
    private String storageBucket;

    /**
     * 对象存储键。
     */
    private String storageKey;

    /**
     * 入库状态。
     */
    private KnowledgeFileIndexStatus indexStatus;

    /**
     * 错误信息。
     */
    private String errorMessage;

    /**
     * 创建时间。
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间。
     */
    private LocalDateTime updatedAt;
}
