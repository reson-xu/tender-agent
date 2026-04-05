package com.tender.agent.knowledgebase.service.file;

import com.tender.agent.framework.core.exception.BizException;
import com.tender.agent.framework.core.response.PageResult;
import com.tender.agent.knowledgebase.client.InMemoryObjectStorageClient;
import com.tender.agent.knowledgebase.constant.KnowledgeBaseConstants;
import com.tender.agent.knowledgebase.core.chunk.model.ChunkOptions;
import com.tender.agent.knowledgebase.core.ingest.model.IngestRequest;
import com.tender.agent.knowledgebase.core.ingest.model.IngestResult;
import com.tender.agent.knowledgebase.core.parse.model.ParseRequest;
import com.tender.agent.knowledgebase.enums.KnowledgeBaseErrorCode;
import com.tender.agent.knowledgebase.enums.KnowledgeFileIndexStatus;
import com.tender.agent.knowledgebase.enums.KnowledgeIndexTaskStatus;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeBaseDO;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeChunkDO;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeFileDO;
import com.tender.agent.knowledgebase.model.dataobject.KnowledgeIndexTaskDO;
import com.tender.agent.knowledgebase.model.dto.ApplyUploadTicketDTO;
import com.tender.agent.knowledgebase.model.dto.CompleteUploadDTO;
import com.tender.agent.knowledgebase.model.dto.KnowledgeFileDTO;
import com.tender.agent.knowledgebase.model.dto.UploadTicketDTO;
import com.tender.agent.knowledgebase.repository.KnowledgeBaseRepository;
import com.tender.agent.knowledgebase.repository.KnowledgeChunkRepository;
import com.tender.agent.knowledgebase.repository.KnowledgeFileRepository;
import com.tender.agent.knowledgebase.repository.KnowledgeIndexTaskRepository;
import com.tender.agent.knowledgebase.service.ingest.KnowledgeIngestService;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Handles knowledge file upload and index flows.
 */
@Service
@RequiredArgsConstructor
public class KnowledgeFileService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;
    private final KnowledgeFileRepository knowledgeFileRepository;
    private final KnowledgeChunkRepository knowledgeChunkRepository;
    private final KnowledgeIndexTaskRepository knowledgeIndexTaskRepository;
    private final InMemoryObjectStorageClient objectStorageClient;
    private final KnowledgeIngestService knowledgeIngestService;

    /**
     * Creates one upload ticket and file metadata.
     *
     * @param knowledgeBaseId knowledge base id
     * @param request upload ticket request
     * @return upload ticket
     */
    public UploadTicketDTO applyUploadTicket(Long knowledgeBaseId, ApplyUploadTicketDTO request) {
        requireKnowledgeBase(knowledgeBaseId);

        LocalDateTime now = LocalDateTime.now();
        String storageKey = knowledgeBaseId + "/" + UUID.randomUUID() + "-" + request.fileName();

        KnowledgeFileDO knowledgeFileDO = KnowledgeFileDO.builder()
            .knowledgeBaseId(knowledgeBaseId)
            .fileName(request.fileName())
            .contentType(request.contentType())
            .fileSize(request.fileSize())
            .storageBucket(KnowledgeBaseConstants.DEFAULT_STORAGE_BUCKET)
            .storageKey(storageKey)
            .indexStatus(KnowledgeFileIndexStatus.PENDING)
            .createdAt(now)
            .updatedAt(now)
            .build();

        KnowledgeFileDO savedFile = knowledgeFileRepository.save(knowledgeFileDO);
        String uploadUrl = objectStorageClient.buildUploadUrl(
            KnowledgeBaseConstants.DEFAULT_UPLOAD_URL_PREFIX,
            savedFile.getStorageKey()
        );

        return new UploadTicketDTO(
            savedFile.getId(),
            savedFile.getStorageBucket(),
            savedFile.getStorageKey(),
            uploadUrl
        );
    }

    /**
     * Marks one file upload as completed by storing its uploaded bytes.
     *
     * @param knowledgeFileId knowledge file id
     * @param request upload completion request
     */
    public void completeUpload(Long knowledgeFileId, CompleteUploadDTO request) {
        KnowledgeFileDO knowledgeFileDO = requireKnowledgeFile(knowledgeFileId);
        byte[] content = decodeBase64(request.base64Content());

        objectStorageClient.putObject(knowledgeFileDO.getStorageBucket(), knowledgeFileDO.getStorageKey(), content);

        knowledgeFileDO.setUpdatedAt(LocalDateTime.now());
        knowledgeFileDO.setErrorMessage(null);

        knowledgeFileRepository.save(knowledgeFileDO);
    }

    /**
     * Runs one local index flow for the supplied file.
     *
     * @param knowledgeFileId knowledge file id
     */
    public void index(Long knowledgeFileId) {
        KnowledgeFileDO knowledgeFileDO = requireKnowledgeFile(knowledgeFileId);

        if (!objectStorageClient.exists(knowledgeFileDO.getStorageBucket(), knowledgeFileDO.getStorageKey())) {
            throw new BizException(KnowledgeBaseErrorCode.KNOWLEDGE_FILE_CONTENT_MISSING);
        }

        LocalDateTime startTime = LocalDateTime.now();

        KnowledgeIndexTaskDO knowledgeIndexTaskDO = KnowledgeIndexTaskDO.builder()
            .knowledgeFileId(knowledgeFileId)
            .taskStatus(KnowledgeIndexTaskStatus.RUNNING)
            .retryCount(0)
            .startedAt(startTime)
            .build();

        knowledgeIndexTaskRepository.save(knowledgeIndexTaskDO);

        knowledgeFileDO.setIndexStatus(KnowledgeFileIndexStatus.RUNNING);
        knowledgeFileDO.setErrorMessage(null);
        knowledgeFileDO.setUpdatedAt(startTime);

        knowledgeFileRepository.save(knowledgeFileDO);

        try {
            byte[] content = objectStorageClient.getObject(
                knowledgeFileDO.getStorageBucket(),
                knowledgeFileDO.getStorageKey()
            );

            IngestResult ingestResult = knowledgeIngestService.ingest(new IngestRequest(
                new ParseRequest(knowledgeFileDO.getFileName(), knowledgeFileDO.getContentType(), content),
                defaultChunkOptions()
            ));

            knowledgeChunkRepository.deleteByKnowledgeFileId(knowledgeFileId);
            knowledgeChunkRepository.saveAll(toChunkDOs(knowledgeFileId, ingestResult));

            knowledgeFileDO.setIndexStatus(KnowledgeFileIndexStatus.SUCCESS);
            knowledgeFileDO.setErrorMessage(null);
            knowledgeFileDO.setUpdatedAt(LocalDateTime.now());

            knowledgeIndexTaskDO.setTaskStatus(KnowledgeIndexTaskStatus.COMPLETED);
            knowledgeIndexTaskDO.setFinishedAt(LocalDateTime.now());
        } catch (Exception exception) {
            String errorMessage = truncateMessage(exception.getMessage());

            knowledgeFileDO.setIndexStatus(KnowledgeFileIndexStatus.FAILED);
            knowledgeFileDO.setErrorMessage(errorMessage);
            knowledgeFileDO.setUpdatedAt(LocalDateTime.now());

            knowledgeIndexTaskDO.setTaskStatus(KnowledgeIndexTaskStatus.FAILED);
            knowledgeIndexTaskDO.setErrorMessage(errorMessage);
            knowledgeIndexTaskDO.setFinishedAt(LocalDateTime.now());

            knowledgeFileRepository.save(knowledgeFileDO);
            knowledgeIndexTaskRepository.save(knowledgeIndexTaskDO);

            throw new BizException(KnowledgeBaseErrorCode.FILE_INDEX_FAILED, errorMessage);
        }

        knowledgeFileRepository.save(knowledgeFileDO);
        knowledgeIndexTaskRepository.save(knowledgeIndexTaskDO);
    }

    /**
     * Lists files under one knowledge base.
     *
     * @param knowledgeBaseId knowledge base id
     * @param pageNo page number
     * @param pageSize page size
     * @return paged file data
     */
    public PageResult<KnowledgeFileDTO> listFiles(Long knowledgeBaseId, int pageNo, int pageSize) {
        requireKnowledgeBase(knowledgeBaseId);

        int resolvedPageNo = pageNo > 0 ? pageNo : KnowledgeBaseConstants.DEFAULT_PAGE_NO;
        int resolvedPageSize = pageSize > 0 ? pageSize : KnowledgeBaseConstants.DEFAULT_PAGE_SIZE;

        List<KnowledgeFileDTO> records = knowledgeFileRepository.findByKnowledgeBaseId(knowledgeBaseId).stream()
            .map(this::toDTO)
            .toList();

        int fromIndex = Math.min((resolvedPageNo - 1) * resolvedPageSize, records.size());
        int toIndex = Math.min(fromIndex + resolvedPageSize, records.size());

        return PageResult.of(records.subList(fromIndex, toIndex), records.size(), resolvedPageNo, resolvedPageSize);
    }

    private KnowledgeBaseDO requireKnowledgeBase(Long knowledgeBaseId) {
        return knowledgeBaseRepository.findById(knowledgeBaseId)
            .orElseThrow(() -> new BizException(KnowledgeBaseErrorCode.KNOWLEDGE_BASE_NOT_FOUND));
    }

    private KnowledgeFileDO requireKnowledgeFile(Long knowledgeFileId) {
        return knowledgeFileRepository.findById(knowledgeFileId)
            .orElseThrow(() -> new BizException(KnowledgeBaseErrorCode.KNOWLEDGE_FILE_NOT_FOUND));
    }

    private byte[] decodeBase64(String base64Content) {
        try {
            return Base64.getDecoder().decode(base64Content);
        } catch (IllegalArgumentException exception) {
            throw new BizException(KnowledgeBaseErrorCode.INVALID_FILE_CONTENT, "base64Content is invalid");
        }
    }

    private ChunkOptions defaultChunkOptions() {
        return new ChunkOptions(
            KnowledgeBaseConstants.DEFAULT_CHUNK_MODE,
            KnowledgeBaseConstants.DEFAULT_CHUNK_MAX_LENGTH,
            KnowledgeBaseConstants.DEFAULT_CHUNK_OVERLAP
        );
    }

    private List<KnowledgeChunkDO> toChunkDOs(Long knowledgeFileId, IngestResult ingestResult) {
        return ingestResult.chunkResult().slices().stream()
            .map(slice -> KnowledgeChunkDO.builder()
                .knowledgeFileId(knowledgeFileId)
                .chunkNo(slice.chunkNo())
                .content(slice.content())
                .pageNo(slice.pageNo())
                .tokenCount(estimateTokenCount(slice.content()))
                .build())
            .toList();
    }

    private int estimateTokenCount(String content) {
        if (content == null || content.isBlank()) {
            return 0;
        }

        return content.length();
    }

    private String truncateMessage(String message) {
        if (message == null || message.isBlank()) {
            return KnowledgeBaseErrorCode.FILE_INDEX_FAILED.getMessage();
        }

        if (message.length() <= 500) {
            return message;
        }

        return message.substring(0, 500);
    }

    private KnowledgeFileDTO toDTO(KnowledgeFileDO knowledgeFileDO) {
        return new KnowledgeFileDTO(
            knowledgeFileDO.getId(),
            knowledgeFileDO.getKnowledgeBaseId(),
            knowledgeFileDO.getFileName(),
            knowledgeFileDO.getContentType(),
            knowledgeFileDO.getFileSize(),
            knowledgeFileDO.getIndexStatus(),
            knowledgeFileDO.getErrorMessage(),
            knowledgeFileDO.getCreatedAt(),
            knowledgeFileDO.getUpdatedAt()
        );
    }
}
