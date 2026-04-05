package com.tender.agent.knowledgebase.config;

import org.apache.tika.Tika;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers third-party core beans.
 */
@Configuration(proxyBeanMethods = false)
public class KnowledgeBaseCoreConfiguration {

    @Bean
    public Tika tika() {
        return new Tika();
    }
}
