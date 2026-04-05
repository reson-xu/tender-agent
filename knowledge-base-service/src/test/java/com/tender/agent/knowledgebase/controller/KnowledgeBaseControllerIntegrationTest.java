package com.tender.agent.knowledgebase.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tender.agent.knowledgebase.model.dto.ApplyUploadTicketDTO;
import com.tender.agent.knowledgebase.model.dto.CompleteUploadDTO;
import com.tender.agent.knowledgebase.model.dto.CreateKnowledgeBaseDTO;
import com.tender.agent.knowledgebase.model.dto.RetrievalSearchDTO;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KnowledgeBaseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRunKnowledgeBaseFlowEndToEnd() throws Exception {
        long knowledgeBaseId = createKnowledgeBase();
        long knowledgeFileId = applyUploadTicket(knowledgeBaseId);

        completeUpload(knowledgeFileId);
        indexFile(knowledgeFileId);

        mockMvc.perform(get("/api/knowledge-bases/{knowledgeBaseId}/files", knowledgeBaseId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.records[0].id").value(knowledgeFileId))
            .andExpect(jsonPath("$.data.records[0].indexStatus").value("SUCCESS"));

        mockMvc.perform(post("/api/knowledge/retrieval/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RetrievalSearchDTO(knowledgeBaseId, "alpha", 3))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].knowledgeFileId").value(knowledgeFileId))
            .andExpect(jsonPath("$.data[0].content").value(org.hamcrest.Matchers.containsString("alpha")));

        mockMvc.perform(get("/api/knowledge-bases"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.records[0].id").value(knowledgeBaseId));
    }

    private long createKnowledgeBase() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/knowledge-bases")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new CreateKnowledgeBaseDTO("投标知识库", "用于联调测试")
                )))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
        return jsonNode.path("data").path("id").asLong();
    }

    private long applyUploadTicket(long knowledgeBaseId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/knowledge-bases/{knowledgeBaseId}/files/upload-ticket", knowledgeBaseId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new ApplyUploadTicketDTO("sample.txt", "text/plain", 32L)
                )))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
        return jsonNode.path("data").path("fileId").asLong();
    }

    private void completeUpload(long knowledgeFileId) throws Exception {
        String base64Content = Base64.getEncoder().encodeToString(
            "alpha\n\nbeta\n\n投标方案".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(post("/api/knowledge-files/{knowledgeFileId}/complete-upload", knowledgeFileId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CompleteUploadDTO(base64Content))))
            .andExpect(status().isOk());
    }

    private void indexFile(long knowledgeFileId) throws Exception {
        mockMvc.perform(post("/api/knowledge-files/{knowledgeFileId}/index", knowledgeFileId))
            .andExpect(status().isOk());
    }
}
