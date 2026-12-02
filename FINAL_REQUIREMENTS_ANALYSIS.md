# Final Requirements Analysis - Based on Actual Problem Statement

## 📋 Problem Statement (From Challenge)

**The Situation:**
> "A city council's accounts team receives hundreds of supplier invoices a week as PDFs and scans. Staff retype them into the payment system, and mistakes slip through. Last month one invoice was paid twice."

**Your Task:**
> "Build a tool where a clerk uploads an invoice and sees the extracted fields (vendor, invoice number, dates, line items, totals). The clerk should be able to tell what is safe to approve and what needs a human look."

**Time:** About 4-6 hours

**What to Submit:**
- GitHub repo with README
- Live link OR screen recording
- Questions & Assumptions note
- Verification log: 5+ test invoices

---

## ✅ MUST-HAVE FEATURES (From Requirements)

### 1. File Upload ✅
**Requirement:** "clerk uploads an invoice"
- Must support **PDFs** (text-based)
- Must support **scans** (images/scanned PDFs)
- File validation (type, size)

### 2. Text Extraction ✅
**Requirement:** "as PDFs and scans"
- **PDFBox** for text-based PDFs
- **Tesseract OCR** for scanned invoices ← **REQUIRED!**
- Handle both document types

### 3. AI-Powered Extraction ✅
**Requirement:** "sees the extracted fields"
- Extract: vendor, invoice number, dates, line items, totals
- Use **Gemini API** for structured extraction
- Parse into JSON format

### 4. Validation & Safety Check ✅
**Requirement:** "tell what is safe to approve and what needs a human look"
- Validate required fields exist
- Check financial calculations (subtotal + tax = total)
- Check line items sum correctly
- Status: **"Safe to Approve"** vs **"Needs Review"**

### 5. Human Review UI ✅
**Requirement:** "clerk should be able to tell"
- Clear visual indicators (green/yellow/red)
- Show extracted fields
- Allow corrections if needed
- Approve/Flag workflow

### 6. Testing & Documentation ✅
**Requirement:** "5+ test invoices"
- Test with mix of text PDFs and scanned images
- Document what worked and what didn't
- Verification log

---

## ❌ NICE-TO-HAVE (Not Required for 4-6 Hours)

### Can Skip:
- ❌ MySQL database (use H2 in-memory)
- ❌ Duplicate invoice detection (not mentioned in requirements)
- ❌ Complex multi-level approval workflows
- ❌ User authentication/roles
- ❌ Advanced reporting/analytics
- ❌ Email notifications
- ❌ Deployment (local demo acceptable)
- ❌ Perfect UI polish (clean and functional is enough)

---

## 🎯 WHAT WE'RE BUILDING (Realistic for 4-6 Hours)

### Architecture
```
┌──────────────────────┐
│  React Frontend      │
│  - File upload UI    │
│  - Review workspace  │
│  - Invoice list      │
└──────────┬───────────┘
           │
┌──────────▼───────────┐
│  Spring Boot API     │
│                      │
│  File Processing:    │
│  ├─ Upload handler   │
│  ├─ PDFBox (PDF)     │ ← Text-based PDFs
│  └─ Tesseract (OCR)  │ ← Scanned invoices
│                      │
│  AI Extraction:      │
│  └─ Gemini API       │ ← Parse into JSON
│                      │
│  Validation:         │
│  └─ Business rules   │ ← Safe vs Needs Review
└──────────┬───────────┘
           │
┌──────────▼───────────┐
│  H2 Database         │
│  (In-memory)         │
└──────────────────────┘
```

### Core Flow
```
1. Upload Invoice (PDF/Image)
   ↓
2. Extract Text
   - If PDF with text → PDFBox
   - If scanned/image → Tesseract OCR
   ↓
3. AI Extraction (Gemini)
   - Vendor name
   - Invoice number
   - Invoice date
   - Due date
   - Line items (description, qty, price, amount)
   - Subtotal, tax, total
   ↓
4. Validate
   - Required fields present?
   - Calculations correct?
   ↓
5. Determine Status
   - All good → "SAFE TO APPROVE" (Green)
   - Issues found → "NEEDS REVIEW" (Yellow/Red)
   ↓
6. Show in UI
   - Clerk reviews
   - Can edit if needed
   - Approves or flags for review
```

---

## 🛠️ Technology Stack (Finalized)

### Backend
- **Java 21** + **Spring Boot 3.x**
- **H2 Database** (in-memory, zero setup)
- **Apache PDFBox** (text extraction from PDFs)
- **Tesseract + Tess4j** (OCR for scanned documents)
- **Google Gemini API** (AI extraction)
- **Bean Validation** (input validation)

### Frontend
- **React 18** + **TypeScript**
- **Vite** (fast build)
- **Tailwind CSS** (quick styling)
- **Axios** (API calls)
- **React PDF** (optional: document preview)

### DevOps
- **Git** + **GitHub**
- **Maven** (backend build)
- **npm** (frontend build)
- **Local deployment** (Vercel/Render if time allows)

---

## ⏱️ Realistic 6-Hour Timeline

| Time | Milestone | Deliverable |
|------|-----------|-------------|
| **0.5h** | ✅ Setup & Planning | Architecture, requirements analysis |
| **2.5h** | Backend Implementation | File upload + PDFBox + Tesseract + Gemini + Validation |
| **2h** | Frontend Implementation | Upload UI + Review workspace + Invoice list |
| **0.5h** | Integration Testing | Test with 5 invoices (text + scanned) |
| **0.5h** | Demo + Documentation | Record video, update README |
| **Total** | **6 hours** | Working MVP |

---

## 📊 Database Schema (Simplified)

### Single Entity: Invoice

```sql
CREATE TABLE invoice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- File info
    original_filename VARCHAR(255),
    file_path VARCHAR(500),
    file_type VARCHAR(50), -- PDF, JPG, PNG
    
    -- Extracted data
    vendor_name VARCHAR(255),
    invoice_number VARCHAR(100),
    invoice_date DATE,
    due_date DATE,
    
    -- Financials
    subtotal DECIMAL(12,2),
    tax_amount DECIMAL(12,2),
    total_amount DECIMAL(12,2),
    currency VARCHAR(10),
    
    -- Line items (stored as JSON for simplicity)
    line_items_json TEXT,
    
    -- Processing
    extracted_text TEXT,
    gemini_response TEXT,
    
    -- Validation
    validation_status VARCHAR(50), -- SAFE_TO_APPROVE, NEEDS_REVIEW
    validation_messages TEXT, -- JSON array of issues
    
    -- Workflow
    approval_status VARCHAR(50), -- PENDING, APPROVED, FLAGGED
    reviewed_by VARCHAR(100),
    review_notes TEXT,
    
    -- Timestamps
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

**Why single table?**
- Faster to implement (4-6 hours constraint)
- Good enough for demo
- Can normalize later if needed

---

## 🎯 API Endpoints (Minimal)

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/invoices/upload` | Upload file, process, extract |
| GET | `/api/invoices` | List all invoices |
| GET | `/api/invoices/{id}` | Get invoice details |
| PUT | `/api/invoices/{id}` | Update extracted data |
| POST | `/api/invoices/{id}/approve` | Approve invoice |
| POST | `/api/invoices/{id}/flag` | Flag for review |

**6 endpoints total** - simple and sufficient

---

## 📝 Gemini Extraction Prompt

```
You are an invoice data extraction assistant. Extract structured information from the following invoice text.

Return ONLY valid JSON in this exact format:
{
  "vendorName": "string",
  "invoiceNumber": "string",
  "invoiceDate": "YYYY-MM-DD",
  "dueDate": "YYYY-MM-DD or null",
  "lineItems": [
    {
      "description": "string",
      "quantity": number,
      "unitPrice": number,
      "amount": number
    }
  ],
  "subtotal": number,
  "taxAmount": number,
  "totalAmount": number,
  "currency": "USD"
}

If a field is not found, use null. Do not make up information.

Invoice text:
{extracted_text}
```

---

## ✅ Validation Rules (Simple)

### Required Fields
- Vendor name must exist
- Invoice number must exist
- Invoice date must be valid
- Total amount must be > 0

### Financial Validation
```java
// Check: Subtotal + Tax = Total (±$0.05 tolerance)
BigDecimal calculated = subtotal.add(taxAmount);
BigDecimal difference = calculated.subtract(totalAmount).abs();
if (difference.compareTo(new BigDecimal("0.05")) > 0) {
    addValidationError("Total amount mismatch");
}

// Check: Line items sum to subtotal
BigDecimal lineItemsSum = lineItems.stream()
    .map(LineItem::getAmount)
    .reduce(BigDecimal.ZERO, BigDecimal::add);
if (lineItemsSum.compareTo(subtotal) != 0) {
    addValidationError("Line items don't match subtotal");
}
```

### Status Determination
```java
if (hasErrors) {
    status = "NEEDS_REVIEW";
} else if (allFieldsPresent && calculationsCorrect) {
    status = "SAFE_TO_APPROVE";
} else {
    status = "NEEDS_REVIEW";
}
```

---

## 🧪 Test Scenarios (5 Required)

### Test 1: Normal Text-Based PDF ✅
- **Input:** Clean PDF invoice with all fields
- **Expected:** All fields extracted, validation passes, SAFE_TO_APPROVE
- **Tests:** PDFBox extraction, Gemini parsing, validation logic

### Test 2: Scanned Invoice (OCR) ✅
- **Input:** Scanned image or image-based PDF
- **Expected:** Tesseract extracts text, some fields may be uncertain
- **Tests:** OCR functionality, handling imperfect extraction

### Test 3: Invoice with Calculation Error ✅
- **Input:** Invoice where line items don't match total
- **Expected:** Validation fails, NEEDS_REVIEW status
- **Tests:** Financial validation logic

### Test 4: Missing Required Fields ✅
- **Input:** Invoice missing vendor name or invoice number
- **Expected:** Validation error, NEEDS_REVIEW
- **Tests:** Required field validation

### Test 5: Poor Quality Scan ✅
- **Input:** Low-quality scanned image
- **Expected:** OCR struggles, partial extraction, NEEDS_REVIEW
- **Tests:** Error handling, graceful degradation

---

## 📸 UI Requirements (From Problem)

### Page 1: Upload Invoice
```
┌─────────────────────────────────────┐
│  Upload Invoice                     │
│                                     │
│  ┌───────────────────────────────┐ │
│  │                               │ │
│  │  Drag & drop invoice here     │ │
│  │  or click to browse           │ │
│  │                               │ │
│  │  Supports: PDF, JPG, PNG      │ │
│  └───────────────────────────────┘ │
│                                     │
│  [Processing... 50%]                │
└─────────────────────────────────────┘
```

### Page 2: Review Invoice
```
┌─────────────────────────────────────┐
│  Invoice Review                     │
│                                     │
│  Status: ● SAFE TO APPROVE          │
│                                     │
│  Vendor: ABC Corporation       [✓]  │
│  Invoice #: INV-2024-001       [✓]  │
│  Date: 2024-12-01              [✓]  │
│  Total: $498.75                [✓]  │
│                                     │
│  Line Items:                        │
│  - Office Supplies | 10 | $250.00  │
│  - Printer Paper   | 5  | $75.00   │
│                                     │
│  Validation: All checks passed ✓    │
│                                     │
│  [Approve] [Flag for Review]        │
└─────────────────────────────────────┘
```

### Page 3: Invoice List
```
┌─────────────────────────────────────┐
│  Invoices                           │
│                                     │
│  ● ABC Corp | INV-001 | $498.75    │
│    Status: SAFE TO APPROVE          │
│                                     │
│  ● XYZ Ltd | INV-002 | $1,250.00   │
│    Status: NEEDS REVIEW ⚠           │
└─────────────────────────────────────┘
```

---

## ✅ Success Criteria

The challenge is complete when:

✅ Can upload PDF and image files  
✅ PDFBox extracts text from text-based PDFs  
✅ Tesseract OCR extracts text from scanned invoices  
✅ Gemini extracts structured invoice data  
✅ Validation checks required fields and calculations  
✅ UI shows "Safe to Approve" vs "Needs Review" clearly  
✅ Can approve or flag invoices  
✅ Tested with 5 different invoices (documented)  
✅ 3-5 minute demo video recorded  
✅ README documents the approach  

---

## 🚀 Ready to Build?

**What we're building:**
- File upload → PDFBox/Tesseract → Gemini → Validation → Approval UI

**What we're skipping:**
- MySQL, duplicate detection, auth, deployment (if no time)

**Time:** 6 hours total

**Next step:** Start Milestone 2 - Backend implementation

---

**Last Updated:** December 2, 2026  
**Status:** Requirements finalized, ready to code
