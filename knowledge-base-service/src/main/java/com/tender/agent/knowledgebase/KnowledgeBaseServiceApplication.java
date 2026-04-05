package com.tender.agent.knowledgebase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the knowledge base service application.
 */
@SpringBootApplication(scanBasePackages = "com.tender.agent")
public class KnowledgeBaseServiceApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args application arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(KnowledgeBaseServiceApplication.class, args);
    }
}
