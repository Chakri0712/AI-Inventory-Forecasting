package com.project.inventory.forecasting.llm_integration.services;

import com.project.inventory.forecasting.llm_integration.models.LlmParseBean;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseRequest;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseResponse;
import com.project.inventory.forecasting.llm_integration.repositories.LlmParseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.MockitoAnnotations.openMocks;

class LlmMockParsingServiceTest {

    @Mock
    private LlmParseRepository llmParseRepository;

    @InjectMocks
    private LlmMockParsingService fixture;

    @BeforeEach
    void setUp() {
        openMocks(this);
    }

    @Test
    void parseAndSave_basicExample_extractsAllFields() {
        // Setup
        String input = "Sold 45 units of blue office chairs, Furniture category, on July 15th to the West warehouse.";
        LlmParseRequest req = new LlmParseRequest();
        req.setData(input);

        LlmParseBean savedBean = new LlmParseBean();
        when(llmParseRepository.save(any(LlmParseBean.class))).thenReturn(savedBean);

        // Execute
        LlmParseResponse resp = fixture.parseAndSave(req);

        // Verify
        assertNotNull(resp);
        assertEquals(Integer.valueOf(45), resp.getQuantity());
        assertEquals("blue office chairs", resp.getProductName());
        assertEquals("Furniture", resp.getCategory());
        assertNotNull(resp.getSaleDate());
        assertEquals("West", resp.getLocation());
        verify(llmParseRepository, times(1)).save(any(LlmParseBean.class));
    }

    @Test
    void parseAndSave_alternativeFormat_extractsAllFields() {
        // Setup
        String input = "Sold 45 units of blue office chairs to the chicago furnitures of Furniture category, on 15-12-2024.";
        LlmParseRequest req = new LlmParseRequest();
        req.setData(input);

        LlmParseBean savedBean = new LlmParseBean();
        when(llmParseRepository.save(any(LlmParseBean.class))).thenReturn(savedBean);

        // Execute
        LlmParseResponse resp = fixture.parseAndSave(req);

        // Verify
        assertNotNull(resp);
        assertEquals(Integer.valueOf(45), resp.getQuantity());
        assertEquals("blue office chairs", resp.getProductName());
        assertEquals("Furniture", resp.getCategory());
        assertNotNull(resp.getSaleDate());
        assertEquals("chicago", resp.getLocation());
        verify(llmParseRepository, times(1)).save(any(LlmParseBean.class));
    }

    @Test
    void parseAndSave_emptyInput_throws() {
        // Setup
        LlmParseRequest req = new LlmParseRequest();
        req.setData("");

        // Execute & Verify
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fixture.parseAndSave(req));
        assertEquals("Input data must not be empty", ex.getMessage());
        verifyNoInteractions(llmParseRepository);
    }

    @Test
    void parseAndSave_nullInput_throws() {
        // Setup
        LlmParseRequest req = new LlmParseRequest();
        req.setData(null);

        // Execute & Verify
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fixture.parseAndSave(req));
        assertEquals("Input data must not be empty", ex.getMessage());
        verifyNoInteractions(llmParseRepository);
    }
}
