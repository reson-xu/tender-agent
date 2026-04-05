package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeFileIndexStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Entity
@Table(name = "knowledge_file")
public class KnowledgeFileDO {

    /**
     * 文件主键。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 所属知识库主键。
     */
    @Column(nullable = false)
    private Long knowledgeBaseId;

    /**
     * 文件名。
     */
    @Column(nullable = false, length = 255)
    private String fileName;

    /**
     * 文件内容类型。
     */
    @Column(length = 255)
    private String contentType;

    /**
     * 文件大小，单位为字节。
     */
    private Long fileSize;

    /**
     * 对象存储桶名称。
     */
    @Column(nullable = false, length = 128)
    private String storageBucket;

    /**
     * 对象存储键。
     */
    @Column(nullable = false, length = 512)
    private String storageKey;

    /**
     * 入库状态。
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KnowledgeFileIndexStatus indexStatus;

    /**
     * 错误信息。
     */
    @Column(length = 1024)
    private String errorMessage;

    /**
     * 创建时间。
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间。
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
