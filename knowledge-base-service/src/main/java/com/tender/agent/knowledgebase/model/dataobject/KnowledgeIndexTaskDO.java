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

    private Long id;
    private Long knowledgeFileId;
    private KnowledgeIndexTaskStatus taskStatus;
    private Integer retryCount;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
}
