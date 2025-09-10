package com.project.inventory.forecasting.llm_integration.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.inventory.forecasting.llm_integration.models.LlmParseBean;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseRequest;
import com.project.inventory.forecasting.llm_integration.models.dtos.LlmParseResponse;
import com.project.inventory.forecasting.llm_integration.repositories.LlmParseRepository;

/**
 * Simple LLM parsing service that extracts product, category, quantity, date and location.
 * Handles structured inputs like:
 * "Sold 45 units of blue office chairs, Furniture category, on July 15th to the West warehouse."
 * "Sold 45 units of blue office chairs to the chicago furnitures of Furniture category, on 15-12-2024."
 */
@Service
public class LlmMockParsingService {

    private static final Logger LOG = LoggerFactory.getLogger(LlmMockParsingService.class);

    @Autowired
    private LlmParseRepository llmParseRepository;

    @Transactional
    public LlmParseResponse parseAndSave(LlmParseRequest request) {
        LOG.debug("Parsing incoming LLM text");

        if (request == null || request.getData() == null || request.getData().trim().isEmpty()) {
            LOG.error("Empty input provided");
            throw new IllegalArgumentException("Input data must not be empty");
        }
        
        String text = request.getData();
        LlmParseResponse resp = new LlmParseResponse();
        
        // Extract quantity
        Pattern quantityPattern = Pattern.compile("Sold\\s+(\\d+)\\s+units", Pattern.CASE_INSENSITIVE);
        Matcher quantityMatcher = quantityPattern.matcher(text);
        if (quantityMatcher.find()) {
            resp.setQuantity(Integer.valueOf(quantityMatcher.group(1)));
            LOG.debug("Extracted quantity: {}", resp.getQuantity());
        }
        
        // Extract product name - everything between "units of" and the next comma or category
        int unitsOfIndex = text.toLowerCase().indexOf("units of");
        if (unitsOfIndex != -1) {
            int startIndex = unitsOfIndex + 8; // "units of" length
            int endIndex = text.length();
            
            // Find the nearest delimiter after "units of"
            int commaIndex = text.indexOf(",", startIndex);
            int categoryIndex = text.toLowerCase().indexOf("category", startIndex);
            int toIndex = text.toLowerCase().indexOf(" to ", startIndex);
            int onIndex = text.toLowerCase().indexOf(" on ", startIndex);
            
            if (commaIndex != -1 && commaIndex < endIndex) endIndex = commaIndex;
            if (categoryIndex != -1 && categoryIndex < endIndex) endIndex = categoryIndex - 1;
            if (toIndex != -1 && toIndex < endIndex) endIndex = toIndex;
            if (onIndex != -1 && onIndex < endIndex) endIndex = onIndex;
            
            String productName = text.substring(startIndex, endIndex).trim();
            resp.setProductName(productName);
            LOG.debug("Extracted product name: {}", resp.getProductName());
        }
        
        // Extract category
        Pattern categoryPattern = Pattern.compile("(Furniture|Electronics|Clothing|Food|Books)\\s+category", Pattern.CASE_INSENSITIVE);
        Matcher categoryMatcher = categoryPattern.matcher(text);
        if (categoryMatcher.find()) {
            resp.setCategory(categoryMatcher.group(1));
            LOG.debug("Extracted category: {}", resp.getCategory());
        }
        
        // Extract location
        // First approach - match "to the <location>" pattern
        Pattern locationPattern = Pattern.compile("to\\s+the\\s+([\\w\\s]+?)(?:\\s+of|,|\\.|$)", Pattern.CASE_INSENSITIVE);
        Matcher locationMatcher = locationPattern.matcher(text);
        if (locationMatcher.find()) {
            String location = locationMatcher.group(1).trim();
            
            // Clean up location - remove trailing "warehouse" or "furnitures" if present
            location = location.replaceAll("(?i)\\s+warehouse$", "").replaceAll("(?i)\\s+furnitures$", "");
            
            resp.setLocation(location);
            LOG.debug("Extracted location: {}", resp.getLocation());
        }
        
        // Extract date - try text format
        Pattern textDatePattern = Pattern.compile("on\\s+(Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|May|Jun(?:e)?|Jul(?:y)?|Aug(?:ust)?|Sep(?:tember)?|Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)\\s+([0-3]?\\d)(?:st|nd|rd|th)?", Pattern.CASE_INSENSITIVE);
        Matcher textDateMatcher = textDatePattern.matcher(text);
        if (textDateMatcher.find()) {
            try {
                String month = textDateMatcher.group(1);
                String day = textDateMatcher.group(2);
                String year = String.valueOf(LocalDate.now().getYear()); // default to current year
                
                // Try to find year in the text
                Matcher yearMatcher = Pattern.compile("\\b(\\d{4})\\b").matcher(text);
                if (yearMatcher.find()) {
                    year = yearMatcher.group(1);
                }
                
                String dateStr = month + " " + day + " " + year;
                LocalDate parsed;
                
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d yyyy", Locale.ENGLISH);
                    parsed = LocalDate.parse(dateStr, formatter);
                } catch (Exception e) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d yyyy", Locale.ENGLISH);
                    parsed = LocalDate.parse(dateStr, formatter);
                }
                
                resp.setSaleDate(parsed.toString());
                LOG.debug("Extracted date: {}", resp.getSaleDate());
            } catch (Exception e) {
                LOG.debug("Failed to parse text date: {}", e.getMessage());
            }
        }
        
        // If text date not found, try numeric format
        if (resp.getSaleDate() == null) {
            Pattern numericDatePattern = Pattern.compile("on\\s+(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})", Pattern.CASE_INSENSITIVE);
            Matcher numericDateMatcher = numericDatePattern.matcher(text);
            if (numericDateMatcher.find()) {
                try {
                    int day = Integer.parseInt(numericDateMatcher.group(1));
                    int month = Integer.parseInt(numericDateMatcher.group(2));
                    int year = Integer.parseInt(numericDateMatcher.group(3));
                    
                    LocalDate date = LocalDate.of(year, month, day);
                    resp.setSaleDate(date.toString());
                    LOG.debug("Extracted numeric date: {}", resp.getSaleDate());
                } catch (Exception e) {
                    LOG.debug("Failed to parse numeric date: {}", e.getMessage());
                }
            }
        }
        
        // Persist the parsed data
        try {
            LlmParseBean bean = new LlmParseBean();
            bean.setProductName(resp.getProductName());
            bean.setCategory(resp.getCategory());
            bean.setQuantity(resp.getQuantity());
            bean.setSaleDate(resp.getSaleDate());
            bean.setLocation(resp.getLocation());

            LlmParseBean saved = llmParseRepository.save(bean);
            LOG.debug("Persisted LLM parse result with id={}", saved.getId());
        } catch (Exception ex) {
            LOG.error("Failed to persist LLM parse bean: {}", ex.getMessage());
        }

        return resp;
    }
}
