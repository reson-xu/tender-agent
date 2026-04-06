package com.tender.agent.framework.core.response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tender.agent.framework.core.error.CommonErrorCode;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Verifies the serialization and factory behavior of framework response types.
 */
class ResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldCreateSuccessResponseWithPayload() throws Exception {
        Response<String> response = Response.success("knowledge-base");

        assertEquals(CommonErrorCode.OK.getCode(), response.code());
        assertEquals(CommonErrorCode.OK.getMessage(), response.message());
        assertEquals("knowledge-base", response.data());
        assertEquals(
            "{\"code\":\"OK\",\"message\":\"success\",\"data\":\"knowledge-base\"}",
            objectMapper.writeValueAsString(response)
        );
    }

    @Test
    void shouldCreateFailureResponseFromErrorCode() throws Exception {
        Response<Void> response = Response.failure(CommonErrorCode.VALIDATION_ERROR);

        assertEquals(CommonErrorCode.VALIDATION_ERROR.getCode(), response.code());
        assertEquals(CommonErrorCode.VALIDATION_ERROR.getMessage(), response.message());
        assertNull(response.data());
        assertEquals(
            "{\"code\":\"VALIDATION_ERROR\",\"message\":\"Request validation failed\",\"data\":null}",
            objectMapper.writeValueAsString(response)
        );
    }

    @Test
    void shouldCreatePagedResponsePayload() throws Exception {
        PageResult<String> pageResult = PageResult.of(List.of("doc-a", "doc-b"), 8, 1, 2);
        Response<PageResult<String>> response = Response.success(pageResult);

        assertEquals(2, response.data().records().size());
        assertEquals(8, response.data().total());
        assertEquals(
            "{\"code\":\"OK\",\"message\":\"success\",\"data\":{\"records\":[\"doc-a\",\"doc-b\"],\"total\":8,\"pageNo\":1,\"pageSize\":2}}",
            objectMapper.writeValueAsString(response)
        );
    }
}
