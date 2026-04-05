package com.tender.agent.knowledgebase.config;

import io.milvus.v2.client.ConnectConfig;
import io.milvus.v2.client.MilvusClientV2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers vector infrastructure beans.
 */
@Configuration(proxyBeanMethods = false)
public class KnowledgeBaseVectorConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(prefix = "knowledge-base.vector", name = "backend", havingValue = "milvus")
    public MilvusClientV2 milvusClientV2(KnowledgeBaseVectorProperties vectorProperties) {
        ConnectConfig.ConnectConfigBuilder builder = ConnectConfig.builder()
            .uri(vectorProperties.getMilvus().getUri())
            .dbName(vectorProperties.getMilvus().getDatabaseName());

        if (!vectorProperties.getMilvus().getToken().isBlank()) {
            builder.token(vectorProperties.getMilvus().getToken());
        }

        return new MilvusClientV2(builder.build());
    }
}
