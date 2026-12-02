package com.invoicetrust.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Invoice Entity - Stores all invoice information
 * Simplified single-table design for 4-6 hour challenge
 */
@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // File Information
    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "file_type")
    private String fileType; // PDF, JPG, PNG

    // Extracted Invoice Data
    @Column(name = "vendor_name")
    private String vendorName;

    @Column(name = "invoice_number", length = 100)
    private String invoiceNumber;

    @Column(name = "invoice_date")
    private LocalDate invoiceDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    // Financial Information (using BigDecimal for precision)
    @Column(name = "subtotal", precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "tax_amount", precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "total_amount", precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "currency", length = 10)
    private String currency;

    // Line Items stored as JSON (simplified approach)
    @Column(name = "line_items_json", columnDefinition = "TEXT")
    private String lineItemsJson;

    // Processing Information
    @Column(name = "extracted_text", columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "gemini_response", columnDefinition = "TEXT")
    private String geminiResponse;

    // Validation
    @Column(name = "validation_status", length = 50)
    private String validationStatus; // SAFE_TO_APPROVE, NEEDS_REVIEW

    @Column(name = "validation_messages", columnDefinition = "TEXT")
    private String validationMessages; // JSON array of validation issues

    // Workflow Status
    @Column(name = "approval_status", length = 50)
    private String approvalStatus; // PENDING, APPROVED, FLAGGED

    @Column(name = "reviewed_by", length = 100)
    private String reviewedBy;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    // Timestamps
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (approvalStatus == null) {
            approvalStatus = "PENDING";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
