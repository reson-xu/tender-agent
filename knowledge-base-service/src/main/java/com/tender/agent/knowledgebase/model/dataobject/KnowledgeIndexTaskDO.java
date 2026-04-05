package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeIndexTaskStatus;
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
public class KnowledgeIndexTaskDO {

    /**
     * 任务主键。
     */
    private Long id;

    /**
     * 所属知识文件主键。
     */
    private Long knowledgeFileId;

    /**
     * 任务状态。
     */
    private KnowledgeIndexTaskStatus taskStatus;

    /**
     * 重试次数。
     */
    private Integer retryCount;

    /**
     * 错误信息。
     */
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
