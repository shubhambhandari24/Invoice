package com.invoicetrust.controller;

import com.invoicetrust.dto.ApiResponse;
import com.invoicetrust.dto.InvoiceDTO;
import com.invoicetrust.service.InvoiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Invoice operations
 */
@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class InvoiceController {

    private static final Logger log = LoggerFactory.getLogger(InvoiceController.class);
    
    @Autowired
    private InvoiceService invoiceService;
    
    /**
     * Upload and process invoice
     * POST /api/invoices/upload
     */
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<InvoiceDTO>> uploadInvoice(
            @RequestParam("file") MultipartFile file) {
        
        try {
            log.info("Received upload request for file: {}", file.getOriginalFilename());
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("File is empty"));
            }
            
            // Validate file type
            String filename = file.getOriginalFilename();
            if (filename == null || !isValidFileType(filename)) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid file type. Supported: PDF, JPG, JPEG, PNG"));
            }
            
            // Validate file size (10MB limit)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("File size exceeds 10MB limit"));
            }
            
            // Process invoice
            InvoiceDTO invoice = invoiceService.processInvoice(file);
            
            return ResponseEntity.ok(ApiResponse.success("Invoice processed successfully", invoice));
            
        } catch (Exception e) {
            log.error("Error processing invoice: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error processing invoice: " + e.getMessage()));
        }
    }
    
    /**
     * Get all invoices
     * GET /api/invoices
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getAllInvoices() {
        try {
            List<InvoiceDTO> invoices = invoiceService.getAllInvoices();
            return ResponseEntity.ok(ApiResponse.success("Invoices retrieved successfully", invoices));
        } catch (Exception e) {
            log.error("Error retrieving invoices: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error retrieving invoices: " + e.getMessage()));
        }
    }
    
    /**
     * Get invoice by ID
     * GET /api/invoices/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceDTO>> getInvoiceById(@PathVariable Long id) {
        try {
            InvoiceDTO invoice = invoiceService.getInvoiceById(id);
            return ResponseEntity.ok(ApiResponse.success("Invoice retrieved successfully", invoice));
        } catch (Exception e) {
            log.error("Error retrieving invoice {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Invoice not found: " + e.getMessage()));
        }
    }
    
    /**
     * Update invoice (for corrections)
     * PUT /api/invoices/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InvoiceDTO>> updateInvoice(
            @PathVariable Long id,
            @RequestBody InvoiceDTO updates) {
        
        try {
            InvoiceDTO invoice = invoiceService.updateInvoice(id, updates);
            return ResponseEntity.ok(ApiResponse.success("Invoice updated successfully", invoice));
        } catch (Exception e) {
            log.error("Error updating invoice {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error updating invoice: " + e.getMessage()));
        }
    }
    
    /**
     * Approve invoice
     * POST /api/invoices/{id}/approve
     */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<InvoiceDTO>> approveInvoice(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        
        try {
            String reviewedBy = body != null ? body.get("reviewedBy") : "System";
            InvoiceDTO invoice = invoiceService.approveInvoice(id, reviewedBy);
            return ResponseEntity.ok(ApiResponse.success("Invoice approved successfully", invoice));
        } catch (Exception e) {
            log.error("Error approving invoice {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Error approving invoice: " + e.getMessage()));
        }
    }
    
    /**
     * Flag invoice for review
     * POST /api/invoices/{id}/flag
     */
    @PostMapping("/{id}/flag")
    public ResponseEntity<ApiResponse<InvoiceDTO>> flagInvoice(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        
        try {
            String reviewedBy = body.getOrDefault("reviewedBy", "System");
            String notes = body.getOrDefault("notes", "");
            
            InvoiceDTO invoice = invoiceService.flagInvoice(id, reviewedBy, notes);
            return ResponseEntity.ok(ApiResponse.success("Invoice flagged for review", invoice));
        } catch (Exception e) {
            log.error("Error flagging invoice {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error flagging invoice: " + e.getMessage()));
        }
    }
    
    /**
     * Health check endpoint
     * GET /api/invoices/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("API is running", "OK"));
    }
    
    /**
     * Validate file type
     */
    private boolean isValidFileType(String filename) {
        String lower = filename.toLowerCase();
        return lower.endsWith(".pdf") || 
               lower.endsWith(".jpg") || 
               lower.endsWith(".jpeg") || 
               lower.endsWith(".png");
    }
}
