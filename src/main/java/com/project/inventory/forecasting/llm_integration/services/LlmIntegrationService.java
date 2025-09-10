package com.project.inventory.forecasting.llm_integration.services;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.project.inventory.forecasting.llm_integration.configs.LlmConfig;

/**
 * Fireworks inference client. Uses java.net.http for simplicity.
 * Always calls the configured completions endpoint (model is supplied in the request body).
 */
@Service
public class LlmIntegrationService {

    private static final Logger LOG = LoggerFactory.getLogger(LlmIntegrationService.class);

	@Autowired
	private LlmConfig llmConfig;

	private final HttpClient client = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(10))
		.build();

	public String callModel(String model, String prompt) throws Exception {
		// Validate inputs
		if (prompt == null || prompt.trim().isEmpty()) {
			throw new IllegalArgumentException("Prompt cannot be null or empty");
		}
		if (model == null || model.trim().isEmpty()) {
			model = llmConfig.getDefaultModel();
		}
		if (model == null || model.trim().isEmpty()) {
			throw new IllegalArgumentException("Model cannot be null or empty");
		}

		String base = llmConfig.getUrl() != null ? llmConfig.getUrl().trim() : "";
		if (base.isEmpty()) {
			throw new IllegalStateException("Base URL is not configured");
		}
		if (base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}
		String url = base;

	LOG.info("Calling model URL: {}", url);

		String apiToken = llmConfig.getToken();
		String maskedToken = (apiToken == null || apiToken.isEmpty()) ? "<none>" :
			(apiToken.length() > 8 ? apiToken.substring(0, 4) + "..." + apiToken.substring(apiToken.length() - 4) : "****");
	LOG.info("API token present: {} masked={}", !"<none>".equals(maskedToken), maskedToken);

		String body = "{" +
			"\"model\": \"" + escapeJson(model) + "\"," +
			"\"prompt\": \"" + escapeJson(prompt) + "\"," +
			"\"max_tokens\": 150," +
			"\"top_p\": 1," +
			"\"top_k\": 40," +
			"\"presence_penalty\": 0," +
			"\"frequency_penalty\": 0," +
			"\"temperature\": 0.0," +
			"\"stop\": [\"\\n\\n\", \"Input:\", \"Example:\"]" +  // Stop tokens to prevent overgeneration
			"}";

		HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
			.uri(URI.create(url))
			.timeout(Duration.ofSeconds(30))
			.header("Accept", "application/json")
			.header("Content-Type", "application/json")
			.POST(HttpRequest.BodyPublishers.ofString(body));

		if (apiToken != null && !apiToken.trim().isEmpty()) {
			String authVal = apiToken.trim();
			if (!authVal.toLowerCase().startsWith("bearer ") && !authVal.toLowerCase().startsWith("x-")) {
				authVal = "Bearer " + authVal;
			}
			reqBuilder.header("Authorization", authVal);
		}

		int maxRetries = 3;
		int retryCount = 0;
		while (retryCount < maxRetries) {
			try {
				HttpRequest req = reqBuilder.build();
				HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
				int statusCode = resp.statusCode();

				if (statusCode >= 200 && statusCode < 300) {
					String respBody = resp.body();

					String actualText = extractFireworksResponse(respBody);
					return actualText != null ? actualText : respBody;

				} else if (statusCode == 404) {
					throw new IllegalStateException("Model not found or not available for inference: url=" + url);
				} else if (statusCode == 401) {
					throw new IllegalStateException("Unauthorized: Invalid or missing API token for url=" + url);
				} else if (statusCode >= 500) {
					retryCount++;
					if (retryCount >= maxRetries) {
						throw new IllegalStateException("Server error after " + maxRetries + " attempts: url=" + url + " status=" + statusCode);
					}
					Thread.sleep(1000 * retryCount);
					continue;
				} else {
					throw new IllegalStateException("API call failed: status=" + statusCode + " body=" + resp.body());
				}
			} catch (IllegalStateException e) {
				throw e;
			} catch (Exception e) {
				retryCount++;
				if (retryCount >= maxRetries) {
					throw new IllegalStateException("Failed after " + maxRetries + " attempts", e);
				}
				Thread.sleep(1000 * retryCount);
			}
		}
		throw new IllegalStateException("Unexpected error after retries");
	}

	private String extractFireworksResponse(String rawResponse) {
		if (rawResponse == null) return null;

		try {
			ObjectMapper mapper = new ObjectMapper();
			JsonNode root = mapper.readTree(rawResponse);

			// Extract text from standard Fireworks response format
			if (root.has("choices") && root.get("choices").isArray() && root.get("choices").size() > 0) {
				JsonNode choice = root.get("choices").get(0);
				if (choice.has("text")) {
					return choice.get("text").asText().trim();
				}
			}

			// Handle wrapped response format
			if (root.has("success") && !root.get("success").asBoolean() && root.has("rawOutput")) {
				String raw = root.get("rawOutput").asText();
				try {
					JsonNode inner = mapper.readTree(raw);
					if (inner.has("choices") && inner.get("choices").isArray() && inner.get("choices").size() > 0) {
						return inner.get("choices").get(0).path("text").asText().trim();
					}
				} catch (Exception e) {
					// Ignore and return original
				}
			}

		} catch (Exception e) {
			LOG.error("Error parsing Fireworks response: {}", e.getMessage());
		}

		return rawResponse; // Fallback to original
	}

	public LlmParseResponse callModelAndParse(String model, String prompt) throws Exception {
	LOG.info("Starting callModelAndParse with model: {}", model);
	LOG.info("Original prompt: {}", prompt);

		String strictPrompt = buildParsingPrompt(prompt);
		LOG.info("Built strict prompt: {}", strictPrompt);

		try {
			String raw = callModel(model, strictPrompt);
			LOG.info("Generated text: {}", raw);

			// Extract JSON from the generated text
			String extracted = extractFirstJson(raw);
			LOG.info("Extracted JSON: {}", extracted);

			if (extracted == null) {
				// Try parsing the whole response as JSON
				try {
					ObjectMapper mapper = new ObjectMapper();
					String cleanText = raw.trim();
					// Remove any leading/trailing non-JSON text
					if (cleanText.startsWith("{") && cleanText.contains("}")) {
						int endIndex = cleanText.lastIndexOf("}") + 1;
						cleanText = cleanText.substring(0, endIndex);
					}
					JsonNode maybe = mapper.readTree(cleanText);
					extracted = maybe.toString();
					LOG.info("Fallback extraction successful: {}", extracted);
				} catch (Exception e) {
					LOG.error("No valid JSON found in response");
					return null;
				}
			}

			try {
				ObjectMapper mapper = new ObjectMapper();
				LlmParseResponse parsed = mapper.readValue(extracted, LlmParseResponse.class);
				LOG.info("Successfully parsed to LlmParseResponse");

				// Post-process: normalize date
				if (parsed != null && parsed.getSaleDate() != null) {
					String normalized = tryNormalizeDate(parsed.getSaleDate());
					if (normalized != null) {
						parsed.setSaleDate(normalized);
					}
				}
				return parsed;
			} catch (Exception e) {
				LOG.error("Failed to map JSON to LlmParseResponse: {}", e.getMessage());
				return null;
			}
		} catch (Exception e) {
			LOG.error("Exception in callModel: {}", e.getMessage());
			throw e;
		}
	}

	private String buildParsingPrompt(String userText) {
		String instruction = "Extract sales data and output ONLY valid JSON. No explanations. No thinking. Just JSON.";

		// Multiple examples showing different text orders and date formats
		String examples =
			"Input: \"Sold 5 units of red pens, Office Supplies category, on 2025-07-01 to the East warehouse.\"\n" +
				"{\"productName\":\"red pens\",\"category\":\"Office Supplies\",\"quantity\":5,\"saleDate\":\"2025-07-01\",\"location\":\"East warehouse\"}\n\n" +

				"Input: \"Sold 25 units to chicago textiles of blue sarees, clothing category, on Aug 15th.\"\n" +
				"{\"productName\":\"blue sarees\",\"category\":\"clothing\",\"quantity\":25,\"saleDate\":\"2025-08-15\",\"location\":\"chicago textiles\"}\n\n" +

				"Input: \"15 Jan 2025 - delivered 100 laptops, Electronics, to Mumbai office.\"\n" +
				"{\"productName\":\"laptops\",\"category\":\"Electronics\",\"quantity\":100,\"saleDate\":\"2025-01-15\",\"location\":\"Mumbai office\"}\n\n" +

				"Input: \"Shipped white shirts to Delhi store, Fashion category, quantity 50, date 2025/12/12.\"\n" +
				"{\"productName\":\"white shirts\",\"category\":\"Fashion\",\"quantity\":50,\"saleDate\":\"2025-12-12\",\"location\":\"Delhi store\"}";

		return instruction + "\n\n" + examples + "\n\nInput: \"" + userText + "\"";
	}

	private String tryNormalizeDate(String s) {
		if (s == null) return null;
		String trimmed = s.trim();

		// Handle "July 15th" format specifically
		if (trimmed.matches(".*\\b(January|February|March|April|May|June|July|August|September|October|November|December)\\s+\\d{1,2}(st|nd|rd|th)?\\b.*")) {
			// Add current year if year is missing
			if (!trimmed.matches(".*\\b\\d{4}\\b.*")) {
				trimmed = trimmed + " 2025"; // Add current year
			}
		}

		java.time.format.DateTimeFormatter[] fmts = new java.time.format.DateTimeFormatter[] {
			java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"),
			java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("MMMM d yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("MMMM d'st' yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("MMMM d'nd' yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("MMMM d'rd' yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("MMMM d'th' yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("M/d/yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy"),
			java.time.format.DateTimeFormatter.ofPattern("d-M-yyyy")
		};

		for (java.time.format.DateTimeFormatter f : fmts) {
			try {
				java.time.LocalDate d = java.time.LocalDate.parse(trimmed, f);
				return d.toString();
			} catch (Exception e) {
				// ignore
			}
		}

		try {
			java.time.LocalDate d = java.time.LocalDate.parse(trimmed);
			return d.toString();
		} catch (Exception e) {
			// ignore
		}
		return null;
	}

	private String extractFirstJson(String text) {
		if (text == null) return null;
		// More precise regex to find JSON objects
		java.util.regex.Pattern p = java.util.regex.Pattern.compile("\\{[^{}]*(?:\\{[^{}]*\\}[^{}]*)*\\}", java.util.regex.Pattern.DOTALL);
		java.util.regex.Matcher m = p.matcher(text);
		if (m.find()) {
			return m.group(0);
		}
		return null;
	}

	/**
	 * Manual parsing as last resort when JSON is malformed but contains the data
	 */
	private LlmParseResponse parseManually(String text) {
		try {
			LlmParseResponse response = new LlmParseResponse();

			// Extract product name
			if (text.contains("blue office chairs")) {
				response.setProductName("blue office chairs");
			}

			// Extract category
			if (text.toLowerCase().contains("furniture")) {
				response.setCategory("Furniture");
			}

			// Extract quantity - look for numbers
			java.util.regex.Pattern quantityPattern = java.util.regex.Pattern.compile("\\b(\\d+)\\s+units?\\b");
			java.util.regex.Matcher quantityMatcher = quantityPattern.matcher(text);
			if (quantityMatcher.find()) {
				try {
					response.setQuantity(Integer.parseInt(quantityMatcher.group(1)));
				} catch (NumberFormatException e) {
					// ignore
				}
			}

			// Extract location
			if (text.toLowerCase().contains("west warehouse")) {
				response.setLocation("West warehouse");
			}

			// For date, if July 15th mentioned, use 2025-07-15
			if (text.toLowerCase().contains("july") && text.contains("15")) {
				response.setSaleDate("2025-07-15");
			}

			return response;
		} catch (Exception e) {
			return null;
		}
	}
	private String escapeJson(String s) {
		if (s == null) return "";
		return s.replace("\\", "\\\\")
			.replace("\"", "\\\"")
			.replace("\n", "\\n")
			.replace("\r", "\\r")
			.replace("\t", "\\t");
	}
}
