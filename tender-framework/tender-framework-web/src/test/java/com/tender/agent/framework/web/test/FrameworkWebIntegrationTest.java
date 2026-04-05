package com.tender.agent.framework.web.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.tender.agent.framework.web.aop.ApiLogAspect;
import com.tender.agent.framework.web.exception.GlobalExceptionHandler;
import com.tender.agent.framework.web.filter.RequestIdFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies framework web auto-configuration, exception handling, request identifiers, and API logging.
 */
@SpringBootTest(classes = FrameworkWebIntegrationTest.TestApplication.class)
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class FrameworkWebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void shouldRegisterFrameworkWebBeans() {
        assertThat(applicationContext.getBean(ApiLogAspect.class)).isNotNull();
        assertThat(applicationContext.getBean(GlobalExceptionHandler.class)).isNotNull();
        assertThat(applicationContext.getBean(RequestIdFilter.class)).isNotNull();
    }

    @Test
    void shouldGenerateRequestIdAndLogSuccess(CapturedOutput output) throws Exception {
        String requestId = mockMvc.perform(get("/api/test/success").param("keyword", "knowledge"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.keyword").value("knowledge"))
            .andExpect(header().exists(RequestIdFilter.REQUEST_ID_HEADER))
            .andReturn()
            .getResponse()
            .getHeader(RequestIdFilter.REQUEST_ID_HEADER);

        assertThat(requestId).isNotBlank();
        assertThat(output).contains("api_request_completed");
        assertThat(output).contains("requestId=" + requestId);
        assertThat(output).contains("responseCode=OK");
    }

    @Test
    void shouldReuseIncomingRequestId() throws Exception {
        mockMvc.perform(get("/api/test/success")
                .param("keyword", "knowledge")
                .header(RequestIdFilter.REQUEST_ID_HEADER, "req-123"))
            .andExpect(status().isOk())
            .andExpect(header().string(RequestIdFilter.REQUEST_ID_HEADER, "req-123"));
    }

    @Test
    void shouldConvertBizException() throws Exception {
        mockMvc.perform(get("/api/test/biz").header(RequestIdFilter.REQUEST_ID_HEADER, "biz-123"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("KNOWLEDGE_BASE_EXISTS"))
            .andExpect(jsonPath("$.message").value("Knowledge base already exists"));
    }

    @Test
    void shouldConvertConstraintViolation() throws Exception {
        mockMvc.perform(get("/api/test/constraint").param("page", "0"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("constraint.page")));
    }

    @Test
    void shouldConvertMethodArgumentValidation() throws Exception {
        mockMvc.perform(post("/api/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("name")));
    }

    @Test
    void shouldLogUnexpectedException(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/test/error").header(RequestIdFilter.REQUEST_ID_HEADER, "err-123"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"));

        assertThat(output).contains("api_request_failed");
        assertThat(output).contains("requestId=err-123");
        assertThat(output).contains("java.lang.IllegalStateException");
    }

    @Test
    void shouldMaskSensitiveLogFields(CapturedOutput output) throws Exception {
        mockMvc.perform(post("/api/test/sensitive")
                .header(RequestIdFilter.REQUEST_ID_HEADER, "sensitive-123")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"password\":\"abc123\",\"token\":\"secret-token\",\"description\":\"visible\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"));

        assertThat(output).contains("password=******");
        assertThat(output).contains("token=******");
        assertThat(output).doesNotContain("abc123");
        assertThat(output).doesNotContain("secret-token");
    }

    @Test
    void shouldSanitizeMultipartArguments(CapturedOutput output) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "demo.txt", MediaType.TEXT_PLAIN_VALUE,
            "classified".getBytes());

        mockMvc.perform(multipart("/api/test/upload").file(file).header(RequestIdFilter.REQUEST_ID_HEADER, "file-123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").value("demo.txt"));

        assertThat(output).contains("<multipart:demo.txt>");
        assertThat(output).doesNotContain("classified");
    }

    @SpringBootApplication
    static class TestApplication {
    }
}
