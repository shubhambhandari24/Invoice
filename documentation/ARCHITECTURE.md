# InvoiceTrust AI - System Architecture

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Technology Stack](#technology-stack)
3. [System Components](#system-components)
4. [Data Flow](#data-flow)
5. [Database Design](#database-design)
6. [API Design](#api-design)
7. [Security Architecture](#security-architecture)
8. [Processing Pipeline](#processing-pipeline)

---

## Architecture Overview

InvoiceTrust AI follows a **modular monolithic architecture** with clear separation between:
- **Presentation Layer**: React frontend
- **API Layer**: Spring Boot REST controllers
- **Business Logic Layer**: Service classes with domain logic
- **Data Access Layer**: Spring Data JPA repositories
- **External Integration Layer**: AI, OCR, and document processing

### Why Modular Monolith?

For an MVP with moderate complexity, a modular monolith provides:
- ✅ **Simplicity**: Single deployment unit
- ✅ **Fast development**: No distributed system complexity
- ✅ **Easy testing**: All components testable together
- ✅ **Lower cost**: Single server + database
- ✅ **Future flexibility**: Can extract to microservices later

We specifically avoid unnecessary complexity:
- ❌ No microservices (overkill for MVP scope)
- ❌ No Kafka (no event streaming needed)
- ❌ No Redis (caching not critical yet)
- ❌ No Kubernetes (single container deployment sufficient)

---

## Technology Stack

### Backend Stack

| Component | Technology | Justification |
|-----------|-----------|---------------|
| **Language** | Java 21 | Enterprise-grade, strong typing for financial data |
| **Framework** | Spring Boot 3.x | Mature ecosystem, production-ready |
| **ORM** | Hibernate/JPA | Type-safe database operations |
| **Database** | MySQL 8.x | ACID compliance, good for financial transactions |
| **Build Tool** | Maven | Standard Java build tool |
| **PDF Processing** | Apache PDFBox | Text extraction from PDFs |
| **OCR** | Tesseract | Open-source OCR for scanned documents |
| **AI** | Google Gemini | Structured output for invoice extraction |

### Frontend Stack

| Component | Technology | Justification |
|-----------|-----------|---------------|
| **Framework** | React 18 | Component-based, rich ecosystem |
| **Language** | TypeScript | Type safety prevents runtime errors |
| **Styling** | Tailwind CSS | Rapid UI development, consistent design |
| **Routing** | React Router 6 | Standard routing solution |
| **HTTP Client** | Axios | Promise-based, good error handling |
| **Icons** | Lucide React | Clean, professional icon set |
| **PDF Viewer** | react-pdf | Render PDF previews in browser |

### Development Tools

- **Version Control**: Git + GitHub
- **Testing**: JUnit 5, Mockito, Vitest
- **API Testing**: Postman
- **Frontend Build**: Vite
- **Code Quality**: ESLint, Prettier

---

## System Components

### Backend Modules

```
com.invoicetrust
│
├── config/                     # Spring configuration
│   ├── WebConfig.java         # CORS, interceptors
│   ├── SecurityConfig.java    # Security settings
│   └── GeminiConfig.java      # AI client configuration
│
├── invoice/                    # Invoice management module
│   ├── controller/
│   │   └── InvoiceController.java
│   ├── service/
│   │   ├── InvoiceService.java
│   │   └── InvoiceStorageService.java
│   ├── repository/
│   │   └── InvoiceRepository.java
│   ├── entity/
│   │   ├── Invoice.java
│   │   └── InvoiceLineItem.java
│   ├── dto/
│   │   ├── InvoiceDTO.java
│   │   ├── InvoiceUploadRequest.java
│   │   └── InvoiceUpdateRequest.java
│   └── mapper/
│       └── InvoiceMapper.java
│
├── extraction/                 # AI extraction module
│   ├── service/
│   │   ├── DocumentProcessor.java      # PDF/OCR text extraction
│   │   ├── GeminiExtractionService.java # AI-based extraction
│   │   └── OCRService.java
│   └── dto/
│       ├── ExtractedInvoiceData.java
│       └── ExtractionResult.java
│
├── validation/                 # Business rules validation
│   ├── service/
│   │   ├── ValidationEngine.java
│   │   ├── FinancialValidator.java
│   │   ├── RequiredFieldValidator.java
│   │   └── DateValidator.java
│   ├── entity/
│   │   └── ValidationResult.java
│   └── repository/
│       └── ValidationResultRepository.java
│
├── duplicate/                  # Duplicate detection module
│   └── service/
│       ├── DuplicateDetectionService.java
│       └── InvoiceNormalizer.java
│
├── approval/                   # Approval workflow module
│   ├── controller/
│   │   └── ApprovalController.java
│   ├── service/
│   │   └── ApprovalService.java
│   ├── entity/
│   │   └── ReviewHistory.java
│   └── repository/
│       └── ReviewHistoryRepository.java
│
├── dashboard/                  # Dashboard and reporting
│   ├── controller/
│   │   └── DashboardController.java
│   └── service/
│       └── DashboardService.java
│
├── exception/                  # Global exception handling
│   ├── GlobalExceptionHandler.java
│   ├── InvoiceNotFoundException.java
│   ├── ValidationException.java
│   └── DuplicateInvoiceException.java
│
└── common/                     # Shared utilities
    ├── dto/
    │   ├── ApiResponse.java
    │   └── ErrorResponse.java
    └── util/
        ├── FileValidator.java
        └── CurrencyUtils.java
```

### Frontend Structure

```
src/
├── components/
│   ├── common/                # Reusable UI components
│   │   ├── Button.tsx
│   │   ├── Card.tsx
│   │   ├── Input.tsx
│   │   ├── Badge.tsx
│   │   └── FileUpload.tsx
│   │
│   ├── invoice/               # Invoice-specific components
│   │   ├── InvoiceList.tsx
│   │   ├── InvoiceCard.tsx
│   │   ├── InvoiceViewer.tsx
│   │   └── LineItemsTable.tsx
│   │
│   ├── validation/
│   │   ├── ValidationPanel.tsx
│   │   └── ValidationMessage.tsx
│   │
│   └── layout/
│       ├── Header.tsx
│       ├── Sidebar.tsx
│       └── Layout.tsx
│
├── pages/
│   ├── Dashboard.tsx
│   ├── InvoiceUpload.tsx
│   ├── InvoiceManagement.tsx
│   ├── InvoiceReview.tsx
│   ├── ValidationCenter.tsx
│   └── ApprovalHistory.tsx
│
├── services/
│   ├── api.ts                 # Axios instance
│   ├── invoiceService.ts
│   ├── validationService.ts
│   └── approvalService.ts
│
├── types/
│   ├── Invoice.ts
│   ├── ValidationResult.ts
│   └── ReviewHistory.ts
│
├── hooks/
│   ├── useInvoices.ts
│   └── useInvoiceDetails.ts
│
├── utils/
│   ├── formatters.ts
│   ├── validators.ts
│   └── statusHelpers.ts
│
└── App.tsx
```

---

## Data Flow

### Complete Invoice Processing Flow

```
1. UPLOAD
   User uploads file → Frontend validation → Backend upload endpoint
   ↓
2. STORAGE
   Save file to disk → Create Invoice record → Status: UPLOADED
   ↓
3. TEXT EXTRACTION
   PDF? → PDFBox text extraction
   Image? → Tesseract OCR
   ↓
4. AI EXTRACTION
   Send text to Gemini → Parse structured JSON → Store extraction
   Status: EXTRACTED
   ↓
5. VALIDATION
   Required fields check → Financial calculations → Date validation
   Create ValidationResult records
   ↓
6. DUPLICATE DETECTION
   Check vendor + invoice number → Check similar invoices
   Flag if duplicate found
   ↓
7. DETERMINE REVIEW STATUS
   All validations pass + no duplicate? → GREEN
   Some warnings? → AMBER
   Critical failures or duplicate? → RED
   Status: PENDING or NEEDS_REVIEW or READY_FOR_APPROVAL or BLOCKED
   ↓
8. HUMAN REVIEW
   Clerk views invoice → Corrects if needed → Provides comments
   ↓
9. APPROVAL DECISION
   GREEN status? → Allow approval
   RED status? → Block approval, show reason
   AMBER? → Allow with confirmation
   ↓
10. RECORD HISTORY
    Create ReviewHistory entry → Status: APPROVED or REJECTED
```

---

## Database Design

### Entity Relationship Diagram

```
┌─────────────────────┐
│      Invoice        │
├─────────────────────┤
│ id (PK)            │
│ vendorName         │◄────────┐
│ vendorAddress      │         │
│ vendorTaxId        │         │
│ invoiceNumber      │         │
│ invoiceDate        │         │
│ dueDate            │         │
│ currency           │         │
│ poNumber           │         │
│ subtotal           │         │
│ taxAmount          │         │
│ discount           │         │
│ totalAmount        │         │
│ processingStatus   │         │
│ reviewStatus       │         │
│ originalFileName   │         │
│ fileStoragePath    │         │
│ extractedText      │         │
│ aiRawResponse      │         │
│ createdAt          │         │
│ updatedAt          │         │
└─────────────────────┘         │
         │                      │
         │ 1                    │
         │                      │
         │ N                    │
┌────────▼────────────┐         │
│ InvoiceLineItem     │         │
├─────────────────────┤         │
│ id (PK)            │         │
│ invoiceId (FK)     │─────────┘
│ lineNumber         │
│ description        │
│ quantity           │
│ unitPrice          │
│ taxRate            │
│ lineAmount         │
│ createdAt          │
└─────────────────────┘
         ▲
         │
         │
         │ N
┌────────┴────────────┐
│ ValidationResult    │
├─────────────────────┤
│ id (PK)            │
│ invoiceId (FK)     │
│ validationType     │
│ severity           │  (ERROR, WARNING, INFO)
│ message            │
│ fieldName          │
│ expectedValue      │
│ actualValue        │
│ resolved           │
│ createdAt          │
└─────────────────────┘
         ▲
         │
         │
         │ N
┌────────┴────────────┐
│   ReviewHistory     │
├─────────────────────┤
│ id (PK)            │
│ invoiceId (FK)     │
│ action             │  (UPLOADED, EXTRACTED, CORRECTED, 
│ reviewedBy         │   APPROVED, REJECTED)
│ comments           │
│ previousValue      │  (JSON)
│ updatedValue       │  (JSON)
│ createdAt          │
└─────────────────────┘
```

### Key Database Decisions

1. **BigDecimal for Money**: All financial fields use DECIMAL(19,4) to prevent floating-point errors
2. **Audit Trail**: ReviewHistory stores every action with timestamp and user
3. **Soft Deletes**: Keep deleted invoices for audit purposes (add `deleted` flag if needed)
4. **Indexes**:
   - `idx_vendor_invoice` on (vendorName, invoiceNumber) for duplicate detection
   - `idx_review_status` on (reviewStatus) for filtering
   - `idx_created_at` on (createdAt) for date-based queries
5. **Text Storage**: Store both extractedText and aiRawResponse for debugging

---

## API Design

### REST Endpoints

| Method | Endpoint | Purpose | Request | Response |
|--------|----------|---------|---------|----------|
| POST | `/api/invoices/upload` | Upload invoice | multipart/form-data | InvoiceDTO |
| GET | `/api/invoices` | List invoices | Query params | List<InvoiceDTO> |
| GET | `/api/invoices/{id}` | Get invoice details | - | InvoiceDTO |
| GET | `/api/invoices/{id}/validation` | Get validation results | - | List<ValidationResultDTO> |
| PUT | `/api/invoices/{id}` | Update invoice | InvoiceUpdateRequest | InvoiceDTO |
| POST | `/api/invoices/{id}/approve` | Approve invoice | ApprovalRequest | ApiResponse |
| POST | `/api/invoices/{id}/reject` | Reject invoice | RejectionRequest | ApiResponse |
| GET | `/api/invoices/{id}/history` | Get review history | - | List<ReviewHistoryDTO> |
| GET | `/api/invoices/{id}/document` | Download original | - | File |
| GET | `/api/dashboard/summary` | Dashboard stats | - | DashboardDTO |
| GET | `/api/dashboard/recent` | Recent activity | - | List<ActivityDTO> |

### Standard Response Format

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { ... },
  "timestamp": "2026-12-02T14:30:00Z"
}
```

### Error Response Format

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_FAILED",
    "message": "Invoice validation failed",
    "details": [
      "Vendor name is required",
      "Total amount calculation mismatch"
    ]
  },
  "timestamp": "2026-12-02T14:30:00Z"
}
```

---

## Security Architecture

### 1. API Key Protection
- ✅ Gemini API key stored in environment variables
- ✅ Never exposed to frontend
- ✅ Not committed to version control
- ✅ Backend makes all AI API calls

### 2. File Upload Security
- ✅ Validate file type (magic bytes, not just extension)
- ✅ Limit file size (10MB default)
- ✅ Sanitize filenames (prevent path traversal)
- ✅ Store uploads outside web root
- ✅ Virus scanning (future enhancement)

### 3. Input Validation
- ✅ Bean Validation annotations on DTOs
- ✅ Sanitize user inputs to prevent XSS
- ✅ Parameterized SQL queries (prevent SQL injection)
- ✅ Validate invoice corrections before saving

### 4. Data Protection
- ✅ HTTPS in production
- ✅ CORS configuration to allow only frontend origin
- ✅ Sensitive data not in logs or error messages
- ✅ Document access control (future: user-based)

### 5. Audit Trail
- ✅ Log all approval/rejection actions
- ✅ Track who made corrections
- ✅ Immutable history records
- ✅ Timestamp all operations

---

## Processing Pipeline

### Document Processing Module

```java
// High-level processing flow
public class DocumentProcessor {
    
    // 1. Determine document type
    private DocumentType detectType(File file) {
        // Check MIME type, not just extension
    }
    
    // 2. Extract text
    private String extractText(File file, DocumentType type) {
        if (type == PDF_TEXT) {
            return pdfBoxExtractor.extract(file);
        } else {
            return tesseractOCR.extract(file);
        }
    }
    
    // 3. Send to AI
    private ExtractedInvoiceData callGemini(String text) {
        // Structured prompt for invoice extraction
        // Return validated JSON
    }
    
    // 4. Validate extraction
    private List<ValidationResult> validate(ExtractedInvoiceData data) {
        // Required fields
        // Financial calculations
        // Date logic
        // Duplicate check
    }
}
```

### Validation Engine

```java
public class ValidationEngine {
    
    // Financial validation
    - Subtotal = sum of line items
    - Total = subtotal + tax - discount
    - Use BigDecimal.compareTo() with tolerance
    
    // Required fields
    - Vendor name not null/empty
    - Invoice number not null/empty
    - Invoice date valid
    - Total amount > 0
    
    // Date validation
    - Invoice date not in future
    - Due date after invoice date (if present)
    
    // Business rules
    - Currency must be recognized
    - Quantities must be positive
    - Unit prices must be non-negative
}
```

### Duplicate Detection Algorithm

```java
public class DuplicateDetectionService {
    
    public DuplicateStatus checkDuplicate(Invoice invoice) {
        // 1. Exact match
        String normalizedVendor = normalize(invoice.getVendorName());
        String normalizedNumber = normalize(invoice.getInvoiceNumber());
        
        List<Invoice> exactMatches = repository
            .findByVendorAndInvoiceNumber(normalizedVendor, normalizedNumber);
        
        if (!exactMatches.isEmpty()) {
            return DuplicateStatus.EXACT_DUPLICATE;
        }
        
        // 2. Possible duplicate
        List<Invoice> possibleDuplicates = repository
            .findSimilar(normalizedVendor, 
                         invoice.getTotalAmount(),
                         invoice.getInvoiceDate());
        
        if (!possibleDuplicates.isEmpty()) {
            return DuplicateStatus.POSSIBLE_DUPLICATE;
        }
        
        return DuplicateStatus.NO_DUPLICATE;
    }
}
```

---

## Review Status Determination

```
Determine review status based on validation results:

GREEN (READY_FOR_APPROVAL):
├─ All required fields present
├─ No ERROR-severity validations
├─ Financial calculations pass
├─ No exact duplicate
└─ Allow approval

AMBER (NEEDS_REVIEW):
├─ Some WARNING-severity validations
├─ Possible duplicate flagged
├─ Low AI confidence on some fields
├─ Missing optional information
└─ Allow approval with confirmation

RED (BLOCKED):
├─ ERROR-severity validations
├─ Exact duplicate detected
├─ Financial mismatch unresolved
├─ Required information missing
└─ PREVENT approval
```

---

## Deployment Architecture

### Development Environment
```
localhost:5173 (Frontend - Vite dev server)
     ↓
localhost:8080 (Backend - Spring Boot)
     ↓
localhost:3306 (MySQL)
```

### Production Environment
```
vercel.app (Frontend - Static hosting)
     ↓ HTTPS
render.com (Backend - Container)
     ↓ Secure connection
MySQL Cloud (Managed database)
```

---

## Future Enhancements (Beyond MVP)

1. **Authentication & Authorization**
   - User login/registration
   - Role-based access (Clerk, Supervisor, Manager)
   - Approval limits by role

2. **Advanced Duplicate Detection**
   - Fuzzy matching algorithms
   - Machine learning-based similarity

3. **Batch Processing**
   - Upload multiple invoices at once
   - Background job processing queue

4. **Integration**
   - Export to accounting systems (QuickBooks, Xero)
   - Webhook notifications
   - Email alerts

5. **Analytics**
   - Spending analysis by vendor
   - Processing time metrics
   - AI accuracy tracking

6. **Mobile App**
   - React Native app for approvals
   - Push notifications

7. **Advanced OCR**
   - Handwriting recognition
   - Multi-language support
   - Table extraction improvements

---

**Document Version:** 1.0  
**Last Updated:** December 2, 2026  
**Status:** Architecture defined for MVP implementation
