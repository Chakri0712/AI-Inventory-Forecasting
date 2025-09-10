package com.project.inventory.forecasting.llm_integration.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseRequest;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseResponse;
import com.project.inventory.forecasting.llm_integration.services.LlmMockParsingService;
import com.project.inventory.forecasting.llm_integration.configs.LlmConfig;
import com.project.inventory.forecasting.llm_integration.services.LlmIntegrationService;
import com.project.inventory.forecasting.auditing.services.LogService;

@RestController
@RequestMapping("/api/llm")
public class LlmParseController {

    private static final Logger LOG = LoggerFactory.getLogger(LlmParseController.class);

    @Autowired
    private LlmMockParsingService llmMockService;

    @Autowired
    private LlmIntegrationService llmIntegrationService;

    @Autowired
    private LlmConfig llmConfig;

    @Autowired
    private LogService logService;

    /**
     * Parse free-form text into structured fields using the mock LLM and persist the result.
     *
     * @param request incoming payload containing free-form data
     * @return parsed structured JSON with product_name, category, quantity, sale_date, location
     */
    @PostMapping(value = "/mock-parse", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LlmParseResponse> parse(@RequestBody LlmParseRequest request) {
        LOG.info("Received request to parse free-form LLM text");
        LlmParseResponse resp = llmMockService.parseAndSave(request);
        // Audit log for successful LLM mock parse
        logService.createAndSaveLog(
            null, // No user context for now
            "LLM_MOCK_PARSED",
            "/api/llm/mock-parse",
            String.format("LLM mock parse successful: product_name=%s, category=%s", resp.getProductName(), resp.getCategory())
        );
        return ResponseEntity.ok(resp);
    }

	@PostMapping(value = "/parse", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<LlmParseResponse> llmParse(@RequestBody LlmParseRequest request) throws Exception {
		LOG.info("Received HF parse request (Fireworks)");
		LOG.info("Request data: {}", request.getData());

		if (request == null || request.getData() == null || request.getData().trim().isEmpty()) {
			throw new IllegalArgumentException("Input text must not be empty");
		}

		String prompt = request.getData();
		String model = llmConfig.getDefaultModel();
		LOG.info("Using model: {}", model);
		LOG.info("LLM Config - URL: {}, Token present: {}",
			llmConfig.getUrl(),
			llmConfig.getToken() != null && !llmConfig.getToken().isEmpty());

		if (model == null || model.trim().isEmpty()) {
			throw new IllegalStateException("Default model is not configured");
		}

		LlmParseResponse parsed = llmIntegrationService.callModelAndParse(model, prompt);
		LOG.info("Parsed response: {}", parsed);

		if (parsed == null) {
			LOG.warn("Model returned no valid JSON or mapping failed");
			return ResponseEntity.unprocessableEntity().body(null);
		}
		// Audit log for successful LLM parse
		logService.createAndSaveLog(
			null, // No user context for now
			"LLM_PARSED",
			"/api/llm/parse",
			String.format("LLM parse successful: product_name=%s, category=%s", parsed.getProductName(), parsed.getCategory())
		);
		return ResponseEntity.ok(parsed);
	}

}
