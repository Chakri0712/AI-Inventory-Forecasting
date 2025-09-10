package com.project.inventory.forecasting.llm_integration.controllers;

import com.project.inventory.forecasting.auditing.services.LogService;
import com.project.inventory.forecasting.llm_integration.configs.LlmConfig;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseRequest;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseResponse;
import com.project.inventory.forecasting.llm_integration.services.LlmIntegrationService;
import com.project.inventory.forecasting.llm_integration.services.LlmMockParsingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LlmParseControllerTest {

    @Mock
    private LlmMockParsingService llmMockService;

    @Mock
    private LlmConfig llmConfig;

    @Mock
    private LlmIntegrationService llmIntegrationService;

	@Mock
	private LogService logService;

    @InjectMocks
    private LlmParseController fixture;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void parse_returnsParsedDto() {
        LlmParseRequest req = new LlmParseRequest();
        req.setData("Sold 10 red pens on 2025-08-01 to the East warehouse");

        LlmParseResponse resp = new LlmParseResponse();
        resp.setProductName("red pens");
        resp.setQuantity(10);
        resp.setSaleDate("2025-08-01");

        when(llmMockService.parseAndSave(any(LlmParseRequest.class))).thenReturn(resp);

        ResponseEntity<LlmParseResponse> response = fixture.parse(req);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("red pens", response.getBody().getProductName());
        verify(llmMockService, times(1)).parseAndSave(any(LlmParseRequest.class));
		verify(logService, times(1)).createAndSaveLog(any(), eq("LLM_MOCK_PARSED"), eq("/api/llm/mock-parse"), anyString());

	}

    @Test
    void llmParse_returnsParsedResponse_whenServiceReturnsDto() throws Exception {
        LlmParseRequest req = new LlmParseRequest();
        req.setData("Sold 5 units of red pens on 2025-07-01");

        LlmParseResponse parsed = new LlmParseResponse();
        parsed.setProductName("red pens");
        parsed.setQuantity(5);
        parsed.setSaleDate("2025-07-01");

        when(llmConfig.getDefaultModel()).thenReturn("test-model");
        when(llmIntegrationService.callModelAndParse(anyString(), anyString())).thenReturn(parsed);

        ResponseEntity<LlmParseResponse> resp = fixture.llmParse(req);
        assertNotNull(resp);
        assertEquals(200, resp.getStatusCodeValue());
        assertEquals("red pens", resp.getBody().getProductName());
    }

    @Test
    void llmParse_throwsOnEmptyInput() throws Exception {
        LlmParseRequest req = new LlmParseRequest();
        req.setData("");

        assertThrows(IllegalArgumentException.class, () -> fixture.llmParse(req));
    }
}
