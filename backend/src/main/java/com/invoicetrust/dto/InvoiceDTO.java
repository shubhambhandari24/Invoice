package com.invoicetrust.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for Invoice responses to frontend
 */
@Data
public class InvoiceDTO {
    
    private Long id;
    private String originalFilename;
    private String fileType;
    
    // Extracted Data
    private String vendorName;
    private String invoiceNumber;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    
    // Financial
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private String currency;
    
    // Line items (as JSON string for simplicity)
    private String lineItemsJson;
    
    // Status
    private String validationStatus;
    private String validationMessages;
    private String approvalStatus;
    
    // Review info
    private String reviewedBy;
    private String reviewNotes;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
