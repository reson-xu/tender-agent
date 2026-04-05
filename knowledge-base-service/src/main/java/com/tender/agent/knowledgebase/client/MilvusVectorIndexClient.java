package com.tender.agent.knowledgebase.client;

import com.google.gson.JsonObject;
import com.tender.agent.knowledgebase.config.KnowledgeBaseVectorProperties;
import io.milvus.v2.client.MilvusClientV2;
import io.milvus.v2.common.DataType;
import io.milvus.v2.common.IndexParam;
import io.milvus.v2.service.collection.request.CreateCollectionReq;
import io.milvus.v2.service.collection.request.HasCollectionReq;
import io.milvus.v2.service.collection.request.LoadCollectionReq;
import io.milvus.v2.service.utility.request.FlushReq;
import io.milvus.v2.service.vector.request.DeleteReq;
import io.milvus.v2.service.vector.request.InsertReq;
import io.milvus.v2.service.vector.request.SearchReq;
import io.milvus.v2.service.vector.request.data.FloatVec;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Stores vectors in Milvus.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "knowledge-base.vector", name = "backend", havingValue = "milvus")
public class MilvusVectorIndexClient implements VectorIndexClient {

    private static final String FIELD_CHUNK_ID = "chunk_id";
    private static final String FIELD_KNOWLEDGE_BASE_ID = "knowledge_base_id";
    private static final String FIELD_KNOWLEDGE_FILE_ID = "knowledge_file_id";
    private static final String FIELD_CHUNK_NO = "chunk_no";
    private static final String FIELD_PAGE_NO = "page_no";
    private static final String FIELD_CONTENT = "content";

    private final MilvusClientV2 milvusClient;
    private final KnowledgeBaseVectorProperties vectorProperties;

    @PostConstruct
    public void initializeCollection() {
        HasCollectionReq hasCollectionReq = HasCollectionReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionName(vectorProperties.getMilvus().getCollectionName())
            .build();

        if (Boolean.TRUE.equals(milvusClient.hasCollection(hasCollectionReq))) {
            milvusClient.loadCollection(loadCollectionReq());
            return;
        }

        CreateCollectionReq.FieldSchema chunkIdField = CreateCollectionReq.FieldSchema.builder()
            .name(FIELD_CHUNK_ID)
            .dataType(DataType.Int64)
            .isPrimaryKey(true)
            .autoID(false)
            .build();

        CreateCollectionReq.FieldSchema knowledgeBaseIdField = CreateCollectionReq.FieldSchema.builder()
            .name(FIELD_KNOWLEDGE_BASE_ID)
            .dataType(DataType.Int64)
            .build();

        CreateCollectionReq.FieldSchema knowledgeFileIdField = CreateCollectionReq.FieldSchema.builder()
            .name(FIELD_KNOWLEDGE_FILE_ID)
            .dataType(DataType.Int64)
            .build();

        CreateCollectionReq.FieldSchema chunkNoField = CreateCollectionReq.FieldSchema.builder()
            .name(FIELD_CHUNK_NO)
            .dataType(DataType.Int64)
            .build();

        CreateCollectionReq.FieldSchema pageNoField = CreateCollectionReq.FieldSchema.builder()
            .name(FIELD_PAGE_NO)
            .dataType(DataType.Int64)
            .build();

        CreateCollectionReq.FieldSchema contentField = CreateCollectionReq.FieldSchema.builder()
            .name(FIELD_CONTENT)
            .dataType(DataType.VarChar)
            .maxLength(vectorProperties.getMilvus().getContentMaxLength())
            .build();

        CreateCollectionReq.FieldSchema vectorField = CreateCollectionReq.FieldSchema.builder()
            .name(vectorProperties.getMilvus().getVectorFieldName())
            .dataType(DataType.FloatVector)
            .dimension(vectorProperties.getDimension())
            .build();

        CreateCollectionReq.CollectionSchema collectionSchema = CreateCollectionReq.CollectionSchema.builder()
            .enableDynamicField(false)
            .fieldSchemaList(List.of(
                chunkIdField,
                knowledgeBaseIdField,
                knowledgeFileIdField,
                chunkNoField,
                pageNoField,
                contentField,
                vectorField
            ))
            .build();

        IndexParam vectorIndex = IndexParam.builder()
            .fieldName(vectorProperties.getMilvus().getVectorFieldName())
            .indexName("idx_" + vectorProperties.getMilvus().getVectorFieldName())
            .indexType(IndexParam.IndexType.valueOf(vectorProperties.getMilvus().getIndexType()))
            .metricType(IndexParam.MetricType.valueOf(vectorProperties.getMilvus().getMetricType()))
            .build();

        milvusClient.createCollection(CreateCollectionReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionName(vectorProperties.getMilvus().getCollectionName())
            .description("knowledge chunk vectors")
            .collectionSchema(collectionSchema)
            .indexParams(List.of(vectorIndex))
            .build());

        milvusClient.loadCollection(loadCollectionReq());
    }

    @Override
    public void upsert(List<VectorChunkDocument> documents) {
        if (documents.isEmpty()) {
            return;
        }

        List<JsonObject> data = documents.stream()
            .map(this::toJsonObject)
            .toList();

        milvusClient.insert(InsertReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionName(vectorProperties.getMilvus().getCollectionName())
            .data(data)
            .build());

        milvusClient.flush(FlushReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionNames(List.of(vectorProperties.getMilvus().getCollectionName()))
            .build());
    }

    @Override
    public void deleteByKnowledgeFileId(Long knowledgeFileId) {
        milvusClient.delete(DeleteReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionName(vectorProperties.getMilvus().getCollectionName())
            .filter(FIELD_KNOWLEDGE_FILE_ID + " == " + knowledgeFileId)
            .build());
    }

    @Override
    public List<VectorSearchHit> search(Long knowledgeBaseId, List<Float> queryVector, int topK) {
        SearchReq searchReq = SearchReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionName(vectorProperties.getMilvus().getCollectionName())
            .annsField(vectorProperties.getMilvus().getVectorFieldName())
            .metricType(IndexParam.MetricType.valueOf(vectorProperties.getMilvus().getMetricType()))
            .topK(topK)
            .filter(FIELD_KNOWLEDGE_BASE_ID + " == " + knowledgeBaseId)
            .outputFields(List.of(FIELD_KNOWLEDGE_FILE_ID, FIELD_CHUNK_NO, FIELD_PAGE_NO, FIELD_CONTENT))
            .data(List.of(new FloatVec(queryVector)))
            .build();

        return milvusClient.search(searchReq).getSearchResults().stream()
            .findFirst()
            .orElse(List.of())
            .stream()
            .map(result -> {
                Map<String, Object> entity = result.getEntity();

                return new VectorSearchHit(
                    asLong(entity.get(FIELD_KNOWLEDGE_FILE_ID)),
                    asInteger(entity.get(FIELD_CHUNK_NO)),
                    asString(entity.get(FIELD_CONTENT)),
                    asInteger(entity.get(FIELD_PAGE_NO)),
                    result.getScore().doubleValue()
                );
            })
            .toList();
    }

    private LoadCollectionReq loadCollectionReq() {
        return LoadCollectionReq.builder()
            .databaseName(vectorProperties.getMilvus().getDatabaseName())
            .collectionName(vectorProperties.getMilvus().getCollectionName())
            .build();
    }

    private JsonObject toJsonObject(VectorChunkDocument document) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty(FIELD_CHUNK_ID, document.chunkId());
        jsonObject.addProperty(FIELD_KNOWLEDGE_BASE_ID, document.knowledgeBaseId());
        jsonObject.addProperty(FIELD_KNOWLEDGE_FILE_ID, document.knowledgeFileId());
        jsonObject.addProperty(FIELD_CHUNK_NO, document.chunkNo());
        jsonObject.addProperty(FIELD_PAGE_NO, document.pageNo());
        jsonObject.addProperty(FIELD_CONTENT, truncateContent(document.content()));
        jsonObject.add(vectorProperties.getMilvus().getVectorFieldName(), new com.google.gson.Gson().toJsonTree(document.embedding()));
        return jsonObject;
    }

    private String truncateContent(String content) {
        if (content == null) {
            return "";
        }

        int maxLength = vectorProperties.getMilvus().getContentMaxLength();

        if (content.length() <= maxLength) {
            return content;
        }

        return content.substring(0, maxLength);
    }

    private Long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }

        return Long.valueOf(String.valueOf(value));
    }

    private Integer asInteger(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof Number number) {
            return number.intValue();
        }

        return Integer.valueOf(String.valueOf(value));
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
