package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeBaseStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stores the persisted knowledge base metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeBaseDO {

    private Long id;
    private String name;
    private String description;
    private KnowledgeBaseStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
