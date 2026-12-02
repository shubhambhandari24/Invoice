# Questions and Assumptions

## Questions I Would Ask the City Council

### 1. Document Formats and Volume
**Q:** What invoice formats do you commonly receive?
**Q:** What percentage are scanned vs. text-based PDFs?
**Q:** How many invoices per day/week do you process?
**Q:** What is the typical file size range?

**Assumption for MVP:**
- Support PDF, JPG, JPEG, PNG
- Mix of text-based and scanned documents
- File size limit: 10MB
- Handle ~100 invoices per day

---

### 2. Duplicate Detection Rules
**Q:** What makes an invoice a duplicate in your process?
**Q:** Should we block approval of potential duplicates or just warn?
**Q:** How do you handle amended or corrected invoices with the same number?
**Q:** What's the time window for duplicate checking (30 days, 90 days, all time)?

**Assumption for MVP:**
- Exact duplicate = same vendor + same invoice number
- Possible duplicate = same vendor + similar number + matching amount within 7 days
- Block approval of exact duplicates
- Warn on possible duplicates but allow override with justification
- Check against all historical invoices (no time limit)

---

### 3. Mandatory Information
**Q:** Which fields are absolutely required before approval?
**Q:** Can an invoice be approved without a PO number?
**Q:** Is vendor tax ID required or optional?
**Q:** What about invoices with missing due dates?

**Assumption for MVP:**
- Required fields:
  - Vendor name
  - Invoice number
  - Invoice date
  - Total amount
  - Currency
- Optional but recommended:
  - Due date
  - PO number
  - Vendor tax ID
  - Line item details

---

### 4. Financial Validation Rules
**Q:** What tolerance is acceptable for rounding differences?
**Q:** How should tax be calculated (inclusive or exclusive)?
**Q:** Do you support multiple tax rates on one invoice?
**Q:** What currencies do you work with?

**Assumption for MVP:**
- Rounding tolerance: ±$0.05
- Support both tax-inclusive and tax-exclusive calculations
- Multiple tax rates supported
- Primary currency: USD (but detect and store other currencies)
- Use BigDecimal for all financial calculations

---

### 5. User Authorization
**Q:** Who is authorized to approve invoices?
**Q:** Are there approval limits (e.g., supervisor approval over $10,000)?
**Q:** Should there be separation of duties (uploader ≠ approver)?
**Q:** Do you need multi-level approvals?

**Assumption for MVP:**
- Single-level approval
- Any authenticated user can upload
- Any authenticated user can approve (simple role-based access)
- No approval limits
- Future: Add roles (Clerk, Supervisor, Manager) with limits

---

### 6. System Integration
**Q:** Which accounting or payment systems do you currently use?
**Q:** Do we need to export approved invoices to another system?
**Q:** What data format is required for export (CSV, JSON, XML)?
**Q:** Is there an existing vendor master database?

**Assumption for MVP:**
- Standalone system (no external integrations)
- Export capability planned for future
- No vendor master database integration
- Approved invoices stored in our database

---

### 7. Data Privacy and Retention
**Q:** How long must invoice documents be retained?
**Q:** Are there any privacy regulations we must comply with?
**Q:** Who should have access to invoice history?
**Q:** Should rejected invoices be kept or deleted?

**Assumption for MVP:**
- Retain all invoices indefinitely
- Store documents securely on server (not public)
- All users can view all invoices (no document-level permissions)
- Keep rejected invoices for audit trail
- Use synthetic test data only (no real invoices in demo)

---

### 8. AI Extraction Failure Handling
**Q:** What should happen when AI cannot extract information?
**Q:** Should clerks be able to manually enter all invoice data?
**Q:** How do you want to handle low-confidence extractions?
**Q:** Should the system learn from corrections?

**Assumption for MVP:**
- Allow manual correction of all extracted fields
- Flag low-confidence extractions (below 70% confidence)
- Display warnings but don't block submission
- Store both original AI extraction and human corrections
- Future: Use corrections to improve extraction model

---

### 9. OCR and Document Quality
**Q:** How is the quality of scanned documents you receive?
**Q:** Do you receive handwritten invoices?
**Q:** Are invoices typically in English only?
**Q:** Should we support multi-page invoices?

**Assumption for MVP:**
- Moderate to good quality scans
- No handwritten invoice support
- English language only
- Multi-page PDF support
- OCR preprocessing for better accuracy

---

### 10. User Experience Priorities
**Q:** What is the most time-consuming part of your current process?
**Q:** Would you prefer speed or accuracy?
**Q:** How important is mobile access?
**Q:** What reports do you need?

**Assumption for MVP:**
- Desktop-first, responsive design
- Accuracy over speed (allow time for review)
- Dashboard with summary metrics
- Invoice history and audit trail
- Future: Mobile app, advanced reporting

---

## Key Assumptions Summary

1. **Mixed document types**: Both text PDFs and scanned images
2. **Single approval**: One-step approval, no workflow routing
3. **Conservative blocking**: Prevent approval when critical issues exist
4. **Human-in-the-loop**: AI assists, humans decide
5. **Audit everything**: Complete history of all actions
6. **Security-first**: API keys on backend, documents stored securely
7. **Financial accuracy**: Use BigDecimal, validate calculations deterministically
8. **No automatic actions**: Never auto-approve based on AI confidence alone

---

## Questions I'd Still Ask

If this were a real project engagement, I would schedule follow-up sessions to discuss:

1. **Change management**: How will we train staff on the new system?
2. **Performance SLAs**: What response time is acceptable?
3. **Disaster recovery**: What's the backup and recovery plan?
4. **Future roadmap**: What features beyond MVP are most valuable?
5. **Integration timeline**: When would you want payment system integration?
6. **Vendor communication**: Should suppliers be able to submit invoices directly?

---

**Document Version:** 1.0  
**Last Updated:** December 2, 2026  
**Status:** Initial assumptions for MVP development
