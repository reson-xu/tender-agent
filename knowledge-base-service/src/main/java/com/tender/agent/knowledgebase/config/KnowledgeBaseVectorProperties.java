package com.tender.agent.knowledgebase.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Defines vector index properties.
 */
@Data
@ConfigurationProperties(prefix = "knowledge-base.vector")
public class KnowledgeBaseVectorProperties {

    /**
     * 向量后端类型。
     */
    private String backend = "milvus";

    /**
     * 向量维度。
     */
    private int dimension = 128;

    /**
     * Milvus 配置。
     */
    private MilvusProperties milvus = new MilvusProperties();

    @Data
    public static class MilvusProperties {

        /**
         * Milvus 连接地址。
         */
        private String uri = "http://127.0.0.1:19530";

        /**
         * Milvus 认证信息。
         */
        private String token = "";

        /**
         * Milvus 数据库名称。
         */
        private String databaseName = "default";

        /**
         * Milvus 集合名称。
         */
        private String collectionName = "knowledge_chunk";

        /**
         * Milvus 向量字段名称。
         */
        private String vectorFieldName = "embedding";

        /**
         * Milvus 相似度类型。
         */
        private String metricType = "COSINE";

        /**
         * Milvus 索引类型。
         */
        private String indexType = "AUTOINDEX";

        /**
         * 文本字段最大长度。
         */
        private int contentMaxLength = 8192;
    }
}
