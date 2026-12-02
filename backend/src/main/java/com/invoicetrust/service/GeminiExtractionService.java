package com.invoicetrust.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invoicetrust.dto.ExtractedInvoiceData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Service for extracting structured invoice data using Google Gemini AI
 */
@Service
public class GeminiExtractionService {

    private static final Logger log = LoggerFactory.getLogger(GeminiExtractionService.class);
    
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model:gemini-3.5-flash-lite}")
    private String model;
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    public GeminiExtractionService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
                .build();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Extract structured invoice data from text using Gemini AI
     */
    public ExtractedInvoiceData extractInvoiceData(String invoiceText) {
        String prompt = buildExtractionPrompt(invoiceText);
        return callGemini(List.of(Map.of("text", prompt)));
    }

    /**
     * Extract structured invoice data directly from an image or scanned PDF using Gemini multimodal
     */
    public ExtractedInvoiceData extractInvoiceDataFromFile(byte[] fileBytes, String mimeType) {
        String prompt = buildExtractionPrompt("(See attached invoice document/image)");
        String base64Data = Base64.getEncoder().encodeToString(fileBytes);
        List<Map<String, Object>> parts = List.of(
                Map.of("text", prompt),
                Map.of("inlineData", Map.of(
                        "mimeType", mimeType,
                        "data", base64Data
                ))
        );
        return callGemini(parts);
    }

    private ExtractedInvoiceData callGemini(List<Map<String, Object>> parts) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.error("Gemini API key not configured!");
            throw new RuntimeException("Gemini API key not configured. Please set GEMINI_API_KEY environment variable.");
        }
        
        try {
            log.info("Sending request to Gemini API ({}) for invoice extraction...", model);
            
            String requestBody = buildRequestBody(parts);
            
            // Call Gemini API
            String response = webClient.post()
                    .uri("/models/" + model + ":generateContent")
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            log.debug("Gemini API response received");
            
            // Parse response
            String extractedJson = parseGeminiResponse(response);
            
            // Convert to ExtractedInvoiceData
            ExtractedInvoiceData data = objectMapper.readValue(extractedJson, ExtractedInvoiceData.class);
            
            log.info("Successfully extracted invoice data via Gemini");
            return data;
            
        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to extract invoice data: " + e.getMessage(), e);
        }
    }
    
    /**
     * Build extraction prompt for Gemini
     */
    private String buildExtractionPrompt(String invoiceText) {
        return """
                You are an invoice data extraction assistant. Extract structured information from the following invoice text.
                
                Return ONLY valid JSON in this EXACT format (no markdown, no code blocks):
                {
                  "vendorName": "string or null",
                  "invoiceNumber": "string or null",
                  "invoiceDate": "YYYY-MM-DD or null",
                  "dueDate": "YYYY-MM-DD or null",
                  "lineItems": [
                    {
                      "description": "string",
                      "quantity": number,
                      "unitPrice": number,
                      "amount": number
                    }
                  ],
                  "subtotal": number or null,
                  "taxAmount": number or null,
                  "totalAmount": number or null,
                  "currency": "USD or detected currency"
                }
                
                Rules:
                - Use null for missing fields, never invent data
                - Dates must be in YYYY-MM-DD format
                - All amounts as numbers (not strings)
                - Return ONLY the JSON object, no explanations
                
                Invoice text:
                """ + invoiceText;
    }
    
    /**
     * Build Gemini API request body
     */
    private String buildRequestBody(List<Map<String, Object>> parts) throws Exception {
        Map<String, Object> payload = Map.of(
                "contents", List.of(Map.of("parts", parts)),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "maxOutputTokens", 4096,
                        "responseMimeType", "application/json"
                )
        );
        return objectMapper.writeValueAsString(payload);
    }
    
    /**
     * Parse Gemini API response and extract JSON
     */
    private String parseGeminiResponse(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);
        
        // Navigate to the generated text
        JsonNode candidates = root.path("candidates");
        if (candidates.isEmpty()) {
            throw new RuntimeException("No candidates in Gemini response");
        }
        
        JsonNode parts = candidates.get(0)
                .path("content")
                .path("parts");

        String generatedText = "";
        for (JsonNode part : parts) {
            if (!part.path("thought").asBoolean(false) && part.hasNonNull("text")) {
                generatedText = part.path("text").asText();
                break;
            }
        }
        if (generatedText.isEmpty() && !parts.isEmpty()) {
            generatedText = parts.get(parts.size() - 1).path("text").asText();
        }
        
        log.debug("Generated text: {}", generatedText);
        
        // Clean up response (remove markdown code blocks if present)
        generatedText = generatedText.trim();
        generatedText = generatedText.replaceAll("^```json\\s*", "");
        generatedText = generatedText.replaceAll("^```\\s*", "");
        generatedText = generatedText.replaceAll("\\s*```$", "");
        generatedText = generatedText.trim();
        
        // Validate it's valid JSON
        objectMapper.readTree(generatedText);
        
        return generatedText;
    }
}
