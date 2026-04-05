package com.tender.agent.knowledgebase.model.dataobject;

/**
 * Stores the persisted text chunk metadata.
 */
public class KnowledgeChunkDO {

    private Long id;
    private Long knowledgeFileId;
    private Integer chunkNo;
    private String content;
    private Integer pageNo;
    private Integer tokenCount;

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

    public Integer getChunkNo() {
        return chunkNo;
    }

    public void setChunkNo(Integer chunkNo) {
        this.chunkNo = chunkNo;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getPageNo() {
        return pageNo;
    }

    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    public Integer getTokenCount() {
        return tokenCount;
    }

    public void setTokenCount(Integer tokenCount) {
        this.tokenCount = tokenCount;
    }
}
