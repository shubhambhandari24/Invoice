package com.invoicetrust.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Service for extracting text from documents
 * - PDFBox for text-based PDFs
 * - Tesseract OCR for scanned images and image-based PDFs
 */
@Service
public class DocumentProcessorService {

    private static final Logger log = LoggerFactory.getLogger(DocumentProcessorService.class);
    
    private final Tesseract tesseract;
    private boolean tessDataConfigured = false;
    
    public DocumentProcessorService() {
        // Initialize Tesseract
        this.tesseract = new Tesseract();
        
        // Try to set Tesseract data path (tessdata folder)
        // User needs to have Tesseract installed or provide tessdata
        try {
            // Common paths for tessdata
            String[] possiblePaths = {
                "C:/Program Files/Tesseract-OCR/tessdata",
                "C:/Program Files (x86)/Tesseract-OCR/tessdata",
                "/usr/share/tesseract-ocr/4.00/tessdata",
                "/usr/share/tessdata",
                "./tessdata"
            };
            
            for (String path : possiblePaths) {
                File tessDataDir = new File(path);
                if (tessDataDir.exists()) {
                    tesseract.setDatapath(path);
                    tessDataConfigured = true;
                    log.info("Tesseract data path set to: {}", path);
                    break;
                }
            }
        } catch (Exception e) {
            log.warn("Could not set Tesseract data path. Using default. Error: {}", e.getMessage());
        }
        
        tesseract.setLanguage("eng");
        tesseract.setPageSegMode(1); // Automatic page segmentation with OSD
        tesseract.setOcrEngineMode(1); // Neural nets LSTM engine only
    }

    /**
     * Try to extract text from a document when possible (text-based PDF, or local Tesseract OCR if available).
     * Returns empty if the document is an image or scanned PDF and should be processed directly via Gemini Vision.
     */
    public Optional<String> tryExtractText(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        String fileType = getFileType(filename);

        if ("PDF".equals(fileType)) {
            try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                if (text != null && text.trim().length() > 50) {
                    log.info("Successfully extracted text from PDF using PDFBox");
                    return Optional.of(text.trim());
                }
                log.info("PDF has little or no embedded text (scanned PDF); using vision/OCR path");
            }
        }

        if (tessDataConfigured) {
            try {
                String ocrText = extractFromImage(file);
                if (ocrText != null && !ocrText.trim().isEmpty()) {
                    return Optional.of(ocrText.trim());
                }
            } catch (Exception e) {
                log.warn("Local Tesseract OCR failed ({}); falling back to Gemini multimodal extraction", e.getMessage());
            }
        }

        return Optional.empty();
    }

    /**
     * Resolve MIME type for Gemini multimodal inlineData
     */
    public String resolveMimeType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null && !contentType.isBlank() && !"application/octet-stream".equals(contentType)) {
            return contentType;
        }
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if (filename.endsWith(".pdf")) return "application/pdf";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
    
    /**
     * Extract text from a document file
     * Automatically detects type and uses appropriate extraction method
     */
    public String extractText(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        String fileType = getFileType(filename);
        
        log.info("Extracting text from file: {} (type: {})", filename, fileType);
        
        try {
            if ("PDF".equals(fileType)) {
                return extractFromPDF(file);
            } else if ("IMAGE".equals(fileType)) {
                return extractFromImage(file);
            } else {
                throw new IOException("Unsupported file type: " + fileType);
            }
        } catch (Exception e) {
            log.error("Error extracting text from {}: {}", filename, e.getMessage());
            throw new IOException("Failed to extract text: " + e.getMessage(), e);
        }
    }
    
    /**
     * Extract text from PDF using PDFBox
     * If PDF contains no text (scanned), fallback to OCR
     */
    private String extractFromPDF(MultipartFile file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            // Check if PDF has extractable text
            if (text != null && text.trim().length() > 100) {
                log.info("Successfully extracted text from PDF using PDFBox");
                return text.trim();
            } else {
                // PDF might be scanned, try OCR
                log.info("PDF contains little/no text, attempting OCR...");
                return extractFromImage(file);
            }
        }
    }
    
    /**
     * Extract text from image using Tesseract OCR
     */
    private String extractFromImage(MultipartFile file) throws IOException {
        try {
            // Save file temporarily for Tesseract
            File tempFile = File.createTempFile("invoice_", getFileExtension(file.getOriginalFilename()));
            file.transferTo(tempFile);
            
            // Perform OCR
            String text = tesseract.doOCR(tempFile);
            
            // Clean up
            tempFile.delete();
            
            if (text != null && !text.trim().isEmpty()) {
                log.info("Successfully extracted text using Tesseract OCR");
                return text.trim();
            } else {
                throw new IOException("OCR extraction returned empty text");
            }
            
        } catch (TesseractException e) {
            log.error("Tesseract OCR failed: {}", e.getMessage());
            throw new IOException("OCR extraction failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Determine file type (PDF or IMAGE)
     */
    private String getFileType(String filename) {
        if (filename == null) {
            return "UNKNOWN";
        }
        
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf")) {
            return "PDF";
        } else if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || 
                   lower.endsWith(".png") || lower.endsWith(".tiff") || lower.endsWith(".tif")) {
            return "IMAGE";
        }
        
        return "UNKNOWN";
    }
    
    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return ".tmp";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
}
