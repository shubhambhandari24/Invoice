package com.invoicetrust.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invoicetrust.dto.ExtractedInvoiceData;
import com.invoicetrust.entity.Invoice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for validating invoice data
 */
@Service
public class ValidationService {

    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);
    
    @Value("${validation.rounding.tolerance:0.05}")
    private double roundingTolerance;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Validate invoice and determine status
     * Returns validation messages as JSON array
     */
    public String validateInvoice(Invoice invoice) {
        List<String> issues = new ArrayList<>();
        
        // Check required fields
        if (invoice.getVendorName() == null || invoice.getVendorName().trim().isEmpty()) {
            issues.add("Missing vendor name");
        }
        
        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().trim().isEmpty()) {
            issues.add("Missing invoice number");
        }
        
        if (invoice.getInvoiceDate() == null) {
            issues.add("Missing invoice date");
        }
        
        if (invoice.getTotalAmount() == null || invoice.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            issues.add("Missing or invalid total amount");
        }
        
        // Financial validation
        if (invoice.getSubtotal() != null && invoice.getTaxAmount() != null && invoice.getTotalAmount() != null) {
            validateFinancials(invoice, issues);
        }
        
        // Validate line items if present
        if (invoice.getLineItemsJson() != null && !invoice.getLineItemsJson().trim().isEmpty()) {
            validateLineItems(invoice, issues);
        }
        
        // Determine validation status
        if (issues.isEmpty()) {
            invoice.setValidationStatus("SAFE_TO_APPROVE");
        } else {
            invoice.setValidationStatus("NEEDS_REVIEW");
        }
        
        // Convert issues to JSON
        try {
            return objectMapper.writeValueAsString(issues);
        } catch (Exception e) {
            log.error("Error converting validation issues to JSON", e);
            return "[\"Error processing validation results\"]";
        }
    }
    
    /**
     * Validate financial calculations
     */
    private void validateFinancials(Invoice invoice, List<String> issues) {
        BigDecimal subtotal = invoice.getSubtotal();
        BigDecimal taxAmount = invoice.getTaxAmount();
        BigDecimal totalAmount = invoice.getTotalAmount();
        
        // Calculate expected total
        BigDecimal calculatedTotal = subtotal.add(taxAmount);
        
        // Check if within tolerance
        BigDecimal difference = calculatedTotal.subtract(totalAmount).abs();
        BigDecimal tolerance = new BigDecimal(String.valueOf(roundingTolerance));
        
        if (difference.compareTo(tolerance) > 0) {
            String message = String.format(
                "Total amount mismatch: Subtotal ($%.2f) + Tax ($%.2f) = $%.2f, but invoice total is $%.2f (difference: $%.2f)",
                subtotal, taxAmount, calculatedTotal, totalAmount, difference
            );
            issues.add(message);
            log.warn(message);
        }
    }
    
    /**
     * Validate line items sum to subtotal
     */
    private void validateLineItems(Invoice invoice, List<String> issues) {
        try {
            JsonNode lineItemsNode = objectMapper.readTree(invoice.getLineItemsJson());
            
            if (lineItemsNode.isArray() && lineItemsNode.size() > 0) {
                BigDecimal lineItemsSum = BigDecimal.ZERO;
                
                for (JsonNode item : lineItemsNode) {
                    BigDecimal amount = new BigDecimal(item.get("amount").asText());
                    lineItemsSum = lineItemsSum.add(amount);
                }
                
                // Compare with subtotal
                if (invoice.getSubtotal() != null) {
                    BigDecimal difference = lineItemsSum.subtract(invoice.getSubtotal()).abs();
                    BigDecimal tolerance = new BigDecimal(String.valueOf(roundingTolerance));
                    
                    if (difference.compareTo(tolerance) > 0) {
                        String message = String.format(
                            "Line items sum mismatch: Items sum to $%.2f but subtotal is $%.2f",
                            lineItemsSum, invoice.getSubtotal()
                        );
                        issues.add(message);
                        log.warn(message);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error validating line items: {}", e.getMessage());
            issues.add("Could not validate line items");
        }
    }
}
