package com.tender.agent.knowledgebase.model.dataobject;

import com.tender.agent.knowledgebase.enums.KnowledgeIndexTaskStatus;
import java.time.LocalDateTime;

/**
 * Stores the persisted index task metadata.
 */
public class KnowledgeIndexTaskDO {

    private Long id;
    private Long knowledgeFileId;
    private KnowledgeIndexTaskStatus taskStatus;
    private Integer retryCount;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getKnowledgeFileId() {
        return knowledgeFileId;
    }

    public void setKnowledgeFileId(Long knowledgeFileId) {
        this.knowledgeFileId = knowledgeFileId;
    }

    public KnowledgeIndexTaskStatus getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(KnowledgeIndexTaskStatus taskStatus) {
        this.taskStatus = taskStatus;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }
}
