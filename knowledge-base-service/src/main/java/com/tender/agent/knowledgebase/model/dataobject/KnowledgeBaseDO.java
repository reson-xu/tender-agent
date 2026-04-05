package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeBaseStatus;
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
 * Stores the persisted knowledge base metadata.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "knowledge_base")
public class KnowledgeBaseDO {

    /**
     * 知识库主键。
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 知识库名称。
     */
    @Column(nullable = false, length = 128)
    private String name;

    /**
     * 知识库描述。
     */
    @Column(length = 2048)
    private String description;

    /**
     * 知识库状态。
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private KnowledgeBaseStatus status;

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
