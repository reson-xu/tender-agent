package com.tender.agent.knowledgebase.model.dataobject;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Stores the persisted knowledge file payload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "knowledge_file_payload")
public class KnowledgeFilePayloadDO {

    /**
     * 所属知识文件主键。
     */
    @Id
    private Long knowledgeFileId;

    /**
     * 文件原始内容。
     */
    @Lob
    @Column(nullable = false)
    private byte[] content;
}
