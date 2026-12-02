# InvoiceTrust AI - SIMPLIFIED 4-6 Hour Plan

**Reality Check:** This is a 4-6 hour coding challenge, NOT a production enterprise system.

**Goal:** Demonstrate that AI invoice extraction WORKS with a clean, functional UI.

---

## What We're Actually Building

### Simple Architecture

```
React Frontend (paste invoice text)
        ↓
Spring Boot Backend
        ↓
Gemini AI → Extract invoice data
        ↓
H2 Database (in-memory)
```

**That's it. Keep it simple.**

---

## Simplified Tech Stack

### Backend (2 hours)
- ✅ Spring Boot (quick setup)
- ✅ H2 Database (in-memory, no MySQL setup)
- ✅ File Upload (multipart/form-data)
- ✅ PDFBox (extract text from PDFs) - REQUIRED
- ✅ Tesseract OCR (extract text from scanned images) - REQUIRED
- ✅ Gemini API (AI extraction)
- ✅ Simple validation (required fields, basic math)

### Frontend (2 hours)
- ✅ React + Vite (fast setup)
- ✅ Tailwind CSS (quick styling)
- ✅ File upload (drag & drop)
- ✅ Show extracted fields
- ✅ Show validation status
- ✅ Approve/Flag buttons
- ✅ Invoice list view

---

## 4-Hour Timeline

### Hour 1: Backend Setup + Gemini
**Milestone 2 - Part 1**

- [ ] Spring Boot project (Spring Initializr)
- [ ] H2 database configuration
- [ ] Simple Invoice entity (id, vendor, invoiceNumber, date, amount, status)
- [ ] Repository
- [ ] Gemini API integration
- [ ] POST /api/invoices/extract endpoint

**Input:** Raw invoice text  
**Output:** Extracted JSON (vendor, number, date, amount)

---

### Hour 2: Backend Completion
**Milestone 2 - Part 2**

- [ ] GET /api/invoices (list all)
- [ ] GET /api/invoices/{id} (details)
- [ ] POST /api/invoices/{id}/approve
- [ ] POST /api/invoices/{id}/reject
- [ ] Simple validation (required fields, amount > 0)
- [ ] Test with Postman

---

### Hour 3-4: React Frontend
**Milestone 3**

- [ ] Create React app (npm create vite@latest)
- [ ] Install Tailwind
- [ ] Page 1: Paste invoice text + Extract button
- [ ] Page 2: Show extraction results (vendor, number, date, amount)
- [ ] Page 3: List of invoices with status
- [ ] Approve/Reject buttons
- [ ] Connect to backend API
- [ ] Basic styling (clean, not fancy)

---

### Hour 5: Testing + Demo
**Milestone 4**

- [ ] Test with 2-3 sample invoices
- [ ] Fix any bugs
- [ ] Record 3-minute demo video
- [ ] Update README with:
  - What was built
  - How to run
  - Demo video link
- [ ] Git commit and push

---

### Hour 6: Polish (If Time Allows)
- [ ] Better error handling
- [ ] Loading spinners
- [ ] Toast notifications
- [ ] Responsive design improvements
- [ ] Deploy to Vercel + Render

---

## Simplified Database Schema

```sql
CREATE TABLE invoice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    vendor_name VARCHAR(255),
    invoice_number VARCHAR(100),
    invoice_date DATE,
    total_amount DECIMAL(10,2),
    status VARCHAR(50),  -- EXTRACTED, APPROVED, REJECTED
    raw_text TEXT,
    extracted_json TEXT,
    created_at TIMESTAMP
);
```

**That's the ONLY table we need.**

---

## Simplified API Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | /api/invoices/extract | Paste text, Gemini extracts, save |
| GET | /api/invoices | List all invoices |
| GET | /api/invoices/{id} | Get one invoice |
| POST | /api/invoices/{id}/approve | Approve |
| POST | /api/invoices/{id}/reject | Reject |

**5 endpoints. That's it.**

---

## Simplified Frontend Pages

### Page 1: Extract Invoice
```
┌────────────────────────────────┐
│  Paste Invoice Text Here:      │
│  ┌──────────────────────────┐  │
│  │ [Large text area]        │  │
│  │                          │  │
│  │                          │  │
│  └──────────────────────────┘  │
│                                │
│  [Extract with AI Button]      │
│                                │
│  Results:                      │
│  Vendor: ABC Corp              │
│  Invoice #: INV-001            │
│  Date: 2026-12-01              │
│  Amount: $500.00               │
│                                │
│  [Approve] [Reject]            │
└────────────────────────────────┘
```

### Page 2: Invoice List
```
┌────────────────────────────────┐
│  Invoices                      │
│  ┌──────────────────────────┐  │
│  │ ABC Corp | INV-001 | ...│  │
│  │ Status: APPROVED         │  │
│  ├──────────────────────────┤  │
│  │ XYZ Ltd | INV-002 | ... │  │
│  │ Status: EXTRACTED        │  │
│  └──────────────────────────┘  │
└────────────────────────────────┘
```

---

## What We're Skipping (For 4-6 Hour Timeline)

❌ **No MySQL** - Use H2 in-memory (saves setup time)  
❌ **No complex duplicate detection** - Too time-consuming  
❌ **No advanced validation engine** - Just basic checks  
❌ **No multi-page PDF viewer** - Simple preview only  
❌ **No user authentication** - Focus on core functionality  
❌ **No deployment** - Only if time allows  
❌ **No fancy animations** - Clean UI is enough  

**But we ARE including:**
✅ File upload (required by problem)
✅ PDFBox (for text-based PDFs)
✅ Tesseract OCR (for scanned invoices)
✅ Gemini AI extraction
✅ Basic validation
✅ Approval workflow  

---

## Sample Invoice Text (For Testing)

```
Invoice

ABC Corporation
123 Main Street
New York, NY 10001

Invoice Number: INV-2024-001
Invoice Date: December 1, 2024
Due Date: December 31, 2024

Bill To:
City Council
456 Government Ave
Springfield, IL 62701

Description              Qty    Unit Price    Amount
Office Supplies          10     $25.00        $250.00
Printer Paper            5      $15.00        $75.00
Toner Cartridges        3      $50.00        $150.00

                         Subtotal:    $475.00
                         Tax (5%):    $23.75
                         Total:       $498.75

Please pay within 30 days.
```

---

## Gemini Prompt (Simple)

```
Extract invoice information from this text and return JSON:

{
  "vendorName": "string",
  "invoiceNumber": "string",
  "invoiceDate": "YYYY-MM-DD",
  "totalAmount": number,
  "currency": "string"
}

Invoice text:
[paste here]
```

---

## Success Criteria (Realistic)

✅ Backend extracts invoice data with Gemini  
✅ Frontend shows extracted data  
✅ Can approve/reject invoices  
✅ Can see list of invoices  
✅ 2-3 test invoices work correctly  
✅ Code is clean and commented  
✅ 3-minute demo video recorded  
✅ README explains what was built  

---

## Time Breakdown

| Milestone | Time | Focus |
|-----------|------|-------|
| 1. Setup | 30 min | Done ✅ |
| 2. Backend | 1.5 hours | Spring Boot + Gemini |
| 3. Frontend | 2 hours | React UI |
| 4. Test + Demo | 1 hour | Verify + Record |
| **Total** | **5 hours** | Core functionality |
| (Optional polish) | +1 hour | If time allows |

---

## Questions and Assumptions - SIMPLIFIED

### What We'd Ask:
1. Can we paste invoice text instead of uploading files? (Faster for demo)
2. What fields are most important? (vendor, number, date, amount)
3. Is simple approve/reject enough? (Yes for demo)

### Our Assumptions:
1. **Text input is acceptable** - No need for file upload in 4-6 hours
2. **H2 database is fine** - No MySQL setup needed
3. **Simple validation** - Just check required fields
4. **No deployment required** - Local demo is acceptable
5. **Focus on AI working** - That's the core feature

---

## README Structure (Simple)

```markdown
# InvoiceTrust AI

## The Problem
City councils manually process invoices. This app uses AI to extract invoice data automatically.

## What I Built
- Spring Boot backend with Gemini AI integration
- React frontend with clean UI
- Invoice extraction, approval/rejection workflow

## How to Run
1. Backend: `cd backend && ./mvnw spring-boot:run`
2. Frontend: `cd frontend && npm run dev`
3. Open http://localhost:5173

## Demo Video
[Link to 3-minute demo]

## What Works
- ✅ Paste invoice text
- ✅ AI extracts vendor, number, date, amount
- ✅ Approve/reject invoices
- ✅ View invoice list

## Tech Stack
- Backend: Spring Boot, H2, Gemini API
- Frontend: React, TypeScript, Tailwind CSS

## Time Spent
5 hours total
```

---

**Let's build something simple that WORKS in 4-6 hours!** 🚀

**Current Status:** Setup done (30 min)  
**Next:** Backend with Gemini (1.5 hours)  
**Ready to proceed?**
