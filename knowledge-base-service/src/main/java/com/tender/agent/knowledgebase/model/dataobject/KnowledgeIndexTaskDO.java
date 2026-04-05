package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeIndexTaskStatus;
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
 * Stores the persisted index task metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "knowledge_index_task")
public class KnowledgeIndexTaskDO {

    /**
     * 任务主键。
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
     * 任务状态。
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KnowledgeIndexTaskStatus taskStatus;

    /**
     * 重试次数。
     */
    @Column(nullable = false)
    private Integer retryCount;

    /**
     * 错误信息。
     */
    @Column(length = 1024)
    private String errorMessage;

    /**
     * 开始时间。
     */
    private LocalDateTime startedAt;

    /**
     * 结束时间。
     */
    private LocalDateTime finishedAt;
}
