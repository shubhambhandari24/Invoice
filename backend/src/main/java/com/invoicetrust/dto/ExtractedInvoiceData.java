package com.invoicetrust.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for AI-extracted invoice data from Gemini
 */
@Data
public class ExtractedInvoiceData {
    
    @JsonProperty("vendorName")
    private String vendorName;
    
    @JsonProperty("invoiceNumber")
    private String invoiceNumber;
    
    @JsonProperty("invoiceDate")
    private String invoiceDate; // YYYY-MM-DD format
    
    @JsonProperty("dueDate")
    private String dueDate; // YYYY-MM-DD format, can be null
    
    @JsonProperty("lineItems")
    private List<LineItemData> lineItems;
    
    @JsonProperty("subtotal")
    private BigDecimal subtotal;
    
    @JsonProperty("taxAmount")
    private BigDecimal taxAmount;
    
    @JsonProperty("totalAmount")
    private BigDecimal totalAmount;
    
    @JsonProperty("currency")
    private String currency;
    
    @Data
    public static class LineItemData {
        @JsonProperty("description")
        private String description;
        
        @JsonProperty("quantity")
        private BigDecimal quantity;
        
        @JsonProperty("unitPrice")
        private BigDecimal unitPrice;
        
        @JsonProperty("amount")
        private BigDecimal amount;
    }
}
