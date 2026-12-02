package com.invoicetrust.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invoicetrust.dto.ExtractedInvoiceData;
import com.invoicetrust.dto.InvoiceDTO;
import com.invoicetrust.entity.Invoice;
import com.invoicetrust.repository.InvoiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Main service for invoice processing
 */
@Service
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);
    
    @Autowired
    private InvoiceRepository invoiceRepository;
    
    @Autowired
    private DocumentProcessorService documentProcessor;
    
    @Autowired
    private GeminiExtractionService geminiService;
    
    @Autowired
    private ValidationService validationService;
    
    @Value("${file.upload.dir:./uploads}")
    private String uploadDir;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Process uploaded invoice file
     */
    public InvoiceDTO processInvoice(MultipartFile file) throws IOException {
        log.info("Processing invoice: {}", file.getOriginalFilename());
        
        // Create invoice entity
        Invoice invoice = new Invoice();
        invoice.setOriginalFilename(file.getOriginalFilename());
        invoice.setFileType(getFileType(file));
        
        // Save file to disk
        String filePath = saveFile(file);
        invoice.setFilePath(filePath);
        
        // Step 1 & 2: Extract text (when available) and parse structured data via Gemini AI
        log.info("Step 1: Inspecting document for text extraction...");
        Optional<String> extractedTextOpt = documentProcessor.tryExtractText(file);
        ExtractedInvoiceData extractedData;
        if (extractedTextOpt.isPresent()) {
            String extractedText = extractedTextOpt.get();
            invoice.setExtractedText(extractedText);
            log.info("Extracted {} characters of text; calling Gemini text extraction...", extractedText.length());
            extractedData = geminiService.extractInvoiceData(extractedText);
        } else {
            String mimeType = documentProcessor.resolveMimeType(file);
            invoice.setExtractedText("[Processed via Gemini Vision multimodal extraction (" + mimeType + ")]");
            log.info("Using Gemini multimodal extraction for {} ({})...", file.getOriginalFilename(), mimeType);
            extractedData = geminiService.extractInvoiceDataFromFile(file.getBytes(), mimeType);
        }
        
        // Store Gemini response
        invoice.setGeminiResponse(objectMapper.writeValueAsString(extractedData));
        
        // Map extracted data to invoice
        mapExtractedData(invoice, extractedData);
        
        // Step 3: Validate invoice
        log.info("Step 3: Validating invoice data...");
        String validationMessages = validationService.validateInvoice(invoice);
        invoice.setValidationMessages(validationMessages);
        
        // Save invoice
        invoice = invoiceRepository.save(invoice);
        
        log.info("Invoice processed successfully. ID: {}, Status: {}", 
                 invoice.getId(), invoice.getValidationStatus());
        
        return mapToDTO(invoice);
    }
    
    /**
     * Get all invoices
     */
    public List<InvoiceDTO> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get invoice by ID
     */
    public InvoiceDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));
        return mapToDTO(invoice);
    }
    
    /**
     * Update invoice (for corrections)
     */
    public InvoiceDTO updateInvoice(Long id, InvoiceDTO updates) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));
        
        // Update fields
        if (updates.getVendorName() != null) invoice.setVendorName(updates.getVendorName());
        if (updates.getInvoiceNumber() != null) invoice.setInvoiceNumber(updates.getInvoiceNumber());
        if (updates.getInvoiceDate() != null) invoice.setInvoiceDate(updates.getInvoiceDate());
        if (updates.getDueDate() != null) invoice.setDueDate(updates.getDueDate());
        if (updates.getSubtotal() != null) invoice.setSubtotal(updates.getSubtotal());
        if (updates.getTaxAmount() != null) invoice.setTaxAmount(updates.getTaxAmount());
        if (updates.getTotalAmount() != null) invoice.setTotalAmount(updates.getTotalAmount());
        if (updates.getCurrency() != null) invoice.setCurrency(updates.getCurrency());
        
        // Re-validate after updates
        String validationMessages = validationService.validateInvoice(invoice);
        invoice.setValidationMessages(validationMessages);
        
        invoice = invoiceRepository.save(invoice);
        
        log.info("Invoice {} updated", id);
        return mapToDTO(invoice);
    }
    
    /**
     * Approve invoice
     */
    public InvoiceDTO approveInvoice(Long id, String reviewedBy) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));
        
        // Check if safe to approve
        if ("NEEDS_REVIEW".equals(invoice.getValidationStatus())) {
            List<?> issues = List.of();
            try {
                if (invoice.getValidationMessages() != null) {
                    issues = objectMapper.readValue(invoice.getValidationMessages(), List.class);
                }
            } catch (Exception e) {
                log.warn("Could not parse validation messages: {}", e.getMessage());
            }
            if (!issues.isEmpty()) {
                throw new RuntimeException("Cannot approve invoice with validation issues. Please review and fix issues first.");
            }
        }
        
        invoice.setApprovalStatus("APPROVED");
        invoice.setReviewedBy(reviewedBy);
        invoice = invoiceRepository.save(invoice);
        
        log.info("Invoice {} approved by {}", id, reviewedBy);
        return mapToDTO(invoice);
    }
    
    /**
     * Flag invoice for review
     */
    public InvoiceDTO flagInvoice(Long id, String reviewedBy, String notes) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found with id: " + id));
        
        invoice.setApprovalStatus("FLAGGED");
        invoice.setReviewedBy(reviewedBy);
        invoice.setReviewNotes(notes);
        invoice = invoiceRepository.save(invoice);
        
        log.info("Invoice {} flagged by {}", id, reviewedBy);
        return mapToDTO(invoice);
    }
    
    /**
     * Save uploaded file to disk
     */
    private String saveFile(MultipartFile file) throws IOException {
        // Create upload directory if it doesn't exist
        File uploadDirectory = new File(uploadDir);
        if (!uploadDirectory.exists()) {
            uploadDirectory.mkdirs();
        }
        
        // Generate unique filename
        String timestamp = String.valueOf(System.currentTimeMillis());
        String filename = timestamp + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, filename);
        
        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        log.info("File saved to: {}", filePath.toString());
        return filePath.toString();
    }
    
    /**
     * Map ExtractedInvoiceData to Invoice entity
     */
    private void mapExtractedData(Invoice invoice, ExtractedInvoiceData data) throws IOException {
        invoice.setVendorName(data.getVendorName());
        invoice.setInvoiceNumber(data.getInvoiceNumber());
        invoice.setCurrency(data.getCurrency() != null ? data.getCurrency() : "USD");
        
        // Parse dates
        if (data.getInvoiceDate() != null) {
            try {
                invoice.setInvoiceDate(LocalDate.parse(data.getInvoiceDate(), DateTimeFormatter.ISO_LOCAL_DATE));
            } catch (Exception e) {
                log.warn("Could not parse invoice date: {}", data.getInvoiceDate());
            }
        }
        
        if (data.getDueDate() != null) {
            try {
                invoice.setDueDate(LocalDate.parse(data.getDueDate(), DateTimeFormatter.ISO_LOCAL_DATE));
            } catch (Exception e) {
                log.warn("Could not parse due date: {}", data.getDueDate());
            }
        }
        
        // Financial data
        invoice.setSubtotal(data.getSubtotal());
        invoice.setTaxAmount(data.getTaxAmount());
        invoice.setTotalAmount(data.getTotalAmount());
        
        // Line items as JSON
        if (data.getLineItems() != null) {
            invoice.setLineItemsJson(objectMapper.writeValueAsString(data.getLineItems()));
        }
    }
    
    /**
     * Map Invoice entity to DTO
     */
    private InvoiceDTO mapToDTO(Invoice invoice) {
        InvoiceDTO dto = new InvoiceDTO();
        dto.setId(invoice.getId());
        dto.setOriginalFilename(invoice.getOriginalFilename());
        dto.setFileType(invoice.getFileType());
        dto.setVendorName(invoice.getVendorName());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setInvoiceDate(invoice.getInvoiceDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setTaxAmount(invoice.getTaxAmount());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setCurrency(invoice.getCurrency());
        dto.setLineItemsJson(invoice.getLineItemsJson());
        dto.setValidationStatus(invoice.getValidationStatus());
        dto.setValidationMessages(invoice.getValidationMessages());
        dto.setApprovalStatus(invoice.getApprovalStatus());
        dto.setReviewedBy(invoice.getReviewedBy());
        dto.setReviewNotes(invoice.getReviewNotes());
        dto.setCreatedAt(invoice.getCreatedAt());
        dto.setUpdatedAt(invoice.getUpdatedAt());
        return dto;
    }
    
    /**
     * Get file type from MultipartFile
     */
    private String getFileType(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null) return "UNKNOWN";
        
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf")) return "PDF";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "JPG";
        if (lower.endsWith(".png")) return "PNG";
        return "UNKNOWN";
    }
}
