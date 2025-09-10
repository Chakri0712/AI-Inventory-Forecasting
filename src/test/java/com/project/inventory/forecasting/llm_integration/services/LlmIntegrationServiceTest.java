package com.project.inventory.forecasting.llm_integration.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.inventory.forecasting.llm_integration.configs.LlmConfig;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseResponse;

@ExtendWith(MockitoExtension.class)
class LlmIntegrationServiceTest {

    @Mock
    private LlmConfig llmConfig;

    @InjectMocks
    private LlmIntegrationService service;

    @BeforeEach
    void setup() {
		MockitoAnnotations.openMocks(this);
    }

    @Test
    void callModel_extractsTextFromFireworksResponse_when200() throws Exception {
        when(llmConfig.getUrl()).thenReturn("http://example.com/api");
        when(llmConfig.getToken()).thenReturn("tok1234");

        HttpClient mockClient = Mockito.mock(HttpClient.class);
        @SuppressWarnings("unchecked")
        HttpResponse<String> mockResp = (HttpResponse<String>) Mockito.mock(HttpResponse.class);
        String body = "{\"choices\":[{\"text\":\"{\\\"product_name\\\":\\\"red pens\\\",\\\"category\\\":\\\"Office Supplies\\\",\\\"quantity\\\":5,\\\"sale_date\\\":\\\"2025-07-01\\\",\\\"location\\\":\\\"East warehouse\\\"}\"}]}";

        when(mockResp.statusCode()).thenReturn(200);
        when(mockResp.body()).thenReturn(body);
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(mockResp);

        // Inject mock client into private final field via reflection
        Field clientField = LlmIntegrationService.class.getDeclaredField("client");
        clientField.setAccessible(true);
        clientField.set(service, mockClient);

        String out = service.callModel("test-model", "hello");
        assertNotNull(out);
        assertTrue(out.contains("\"product_name\""));
        assertTrue(out.contains("red pens"));
    }

    @Test
    void callModelAndParse_parsesGeneratedJsonIntoDto() throws Exception {
        // Spy the service and stub callModel to return JSON text
        LlmIntegrationService spy = Mockito.spy(service);

        String json = "{\"productName\":\"blue shirts\",\"category\":\"Fashion\",\"quantity\":10,\"saleDate\":\"2025-08-20\",\"location\":\"Delhi store\"}";
        Mockito.doReturn(json).when(spy).callModel(anyString(), anyString());

        LlmParseResponse parsed = spy.callModelAndParse("test-model", "some prompt");
        assertNotNull(parsed);
        assertEquals("blue shirts", parsed.getProductName());
        assertEquals("Fashion", parsed.getCategory());
        assertEquals(10, parsed.getQuantity().intValue());
        assertEquals("2025-08-20", parsed.getSaleDate());
        assertEquals("Delhi store", parsed.getLocation());
    }
}
