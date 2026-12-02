# Development Roadmap

This document outlines the incremental development plan for InvoiceTrust AI.

---

## Milestone 1: Project Setup ✅ IN PROGRESS

**Goal:** Establish project foundation and architecture

### Tasks
- [x] Create project structure
- [x] Define architecture and technology stack
- [x] Document questions and assumptions
- [x] Create development roadmap
- [x] Setup .gitignore and environment templates
- [ ] Initialize Git repository
- [ ] Create GitHub repository

### Deliverables
- Project folder structure
- Architecture documentation
- Questions and assumptions document
- Verification log template
- Environment variable template

### Verification
- All documentation is clear and complete
- Architecture decisions are justified
- Ready to start coding

---

## Milestone 2: Backend Foundation

**Goal:** Setup Spring Boot backend with database connectivity

### Tasks
- [ ] Initialize Spring Boot project (Spring Initializr)
- [ ] Configure MySQL database connection
- [ ] Create Invoice entity with JPA annotations
- [ ] Create InvoiceLineItem entity
- [ ] Create ValidationResult entity
- [ ] Create ReviewHistory entity
- [ ] Setup repositories
- [ ] Configure application.properties
- [ ] Test database connection
- [ ] Create initial database migrations

### Deliverables
- Working Spring Boot application
- Database schema created
- Entity relationships established
- Basic repository methods

### Verification
- Application starts without errors
- Database tables are created
- Can save and retrieve test Invoice entity

**Estimated Time:** 2-3 hours

---

## Milestone 3: Invoice Upload & PDF Extraction

**Goal:** Handle file uploads and extract text from PDFs

### Tasks
- [ ] Create file upload endpoint (POST /api/invoices/upload)
- [ ] Implement file validation (type, size, content)
- [ ] Configure file storage (local filesystem)
- [ ] Integrate Apache PDFBox for text extraction
- [ ] Create DocumentProcessor service
- [ ] Handle text-based PDF extraction
- [ ] Store extracted text in database
- [ ] Update processing status
- [ ] Create InvoiceDTO and mappers
- [ ] Test with sample PDF invoices

### Deliverables
- Working file upload API
- PDF text extraction
- Uploaded files stored securely
- Processing status tracking

### Verification
- Upload PDF via Postman → Success response
- Extracted text saved in database
- Original file accessible
- Status updates correctly

**Estimated Time:** 3-4 hours

---

## Milestone 4: OCR & Gemini AI Integration

**Goal:** Process scanned documents and extract structured invoice data with AI

### Tasks
- [ ] Install and configure Tesseract OCR
- [ ] Create OCRService for image processing
- [ ] Implement OCR preprocessing (if needed)
- [ ] Integrate Google Gemini API
- [ ] Design structured prompt for invoice extraction
- [ ] Create GeminiExtractionService
- [ ] Parse and validate Gemini JSON response
- [ ] Handle extraction failures gracefully
- [ ] Store AI confidence scores
- [ ] Store raw AI response for debugging
- [ ] Test with both text PDFs and scanned images

### Deliverables
- OCR processing for scanned documents
- AI-powered invoice data extraction
- Structured ExtractedInvoiceData
- Error handling for failed extractions

### Verification
- Upload scanned invoice → OCR extracts text
- Gemini returns structured JSON
- All fields properly mapped to Invoice entity
- Low-quality documents handled gracefully

**Estimated Time:** 4-5 hours

---

## Milestone 5: Validation Engine & Duplicate Detection

**Goal:** Implement business rules validation and duplicate checking

### Tasks
- [ ] Create ValidationEngine service
- [ ] Implement RequiredFieldValidator
- [ ] Implement FinancialValidator (BigDecimal calculations)
- [ ] Implement DateValidator
- [ ] Create ValidationResult records
- [ ] Implement DuplicateDetectionService
- [ ] Create InvoiceNormalizer utility
- [ ] Implement exact duplicate matching
- [ ] Implement possible duplicate detection
- [ ] Create review status determination logic
- [ ] Add validation results endpoint
- [ ] Test with various invoice scenarios

### Deliverables
- Complete validation engine
- Duplicate detection working
- Review status (GREEN/AMBER/RED) determined
- Validation results stored and retrievable

### Verification
- Invoice with calculation error → Validation fails
- Duplicate invoice upload → Flagged correctly
- Valid invoice → GREEN status
- Missing fields → AMBER status with warnings

**Estimated Time:** 4-5 hours

---

## Milestone 6: Invoice Correction & Approval Workflow

**Goal:** Allow human review, corrections, and approval/rejection

### Tasks
- [ ] Create invoice update endpoint (PUT /api/invoices/{id})
- [ ] Implement correction tracking (original vs corrected)
- [ ] Create ApprovalService
- [ ] Implement approval business rules
- [ ] Create approve endpoint (POST /api/invoices/{id}/approve)
- [ ] Create reject endpoint (POST /api/invoices/{id}/reject)
- [ ] Block approval when status is RED
- [ ] Record all actions in ReviewHistory
- [ ] Create review history endpoint
- [ ] Implement transaction safety for approvals
- [ ] Test approval workflow thoroughly

### Deliverables
- Invoice correction functionality
- Approval/rejection workflow
- Complete audit trail
- Approval blocking for critical issues

### Verification
- Correct invoice data → Changes saved
- Approve valid invoice → Status updated to APPROVED
- Try to approve blocked invoice → Error response
- Review history shows all actions

**Estimated Time:** 3-4 hours

---

## Milestone 7: React Frontend & Backend Integration

**Goal:** Build React frontend and connect to backend APIs

### Tasks
- [ ] Initialize React + TypeScript + Vite project
- [ ] Setup Tailwind CSS
- [ ] Configure React Router
- [ ] Create Axios API service
- [ ] Implement Dashboard page (summary stats)
- [ ] Implement Invoice Upload page
- [ ] Implement Invoice Management page (list)
- [ ] Implement Invoice Review Workspace
- [ ] Implement Validation Center
- [ ] Implement Approval History page
- [ ] Create reusable UI components
- [ ] Integrate with all backend APIs
- [ ] Handle loading and error states
- [ ] Display validation messages clearly

### Deliverables
- Complete React application
- All 6 screens functional
- API integration working
- Professional UI components

### Verification
- Navigate through all pages
- Upload invoice via UI → Success
- View invoice details
- Correct invoice data
- Approve/reject invoice
- View history

**Estimated Time:** 6-8 hours

---

## Milestone 8: Professional UX & Responsive Design

**Goal:** Polish UI/UX to enterprise quality

### Tasks
- [ ] Design consistent color scheme (financial SaaS theme)
- [ ] Implement status badges (GREEN/AMBER/RED)
- [ ] Create professional dashboard charts
- [ ] Implement PDF preview component
- [ ] Add document zoom controls
- [ ] Design split-screen review workspace
- [ ] Improve form layouts and spacing
- [ ] Add loading spinners and progress indicators
- [ ] Implement toast notifications
- [ ] Make all pages responsive (mobile, tablet, desktop)
- [ ] Improve accessibility (ARIA labels, keyboard nav)
- [ ] Add helpful empty states
- [ ] Polish animations and transitions

### Deliverables
- Professional, polished UI
- Responsive on all devices
- Clear status indicators
- Smooth user experience

### Verification
- Test on different screen sizes
- Check color contrast (accessibility)
- Navigate using keyboard only
- Verify all interactive elements work
- Get feedback on visual design

**Estimated Time:** 4-5 hours

---

## Milestone 9: Testing with Five Invoice Scenarios

**Goal:** Thoroughly test with realistic invoice data

### Tasks
- [ ] Create 5 test invoice documents:
  - Test 1: Normal, valid invoice (text PDF)
  - Test 2: Duplicate invoice
  - Test 3: Poor quality scanned invoice
  - Test 4: Invoice with calculation errors
  - Test 5: Invoice with missing information
- [ ] Execute complete workflow for each test
- [ ] Document extraction results
- [ ] Document validation results
- [ ] Document AI mistakes and corrections
- [ ] Document approval/rejection outcomes
- [ ] Write unit tests for critical components:
  - Financial calculation validation
  - Duplicate detection logic
  - Required field validation
  - Approval workflow rules
- [ ] Run all tests and fix issues
- [ ] Update verification log with results

### Deliverables
- 5 documented test scenarios
- Unit test coverage for critical logic
- Verification log updated
- All known bugs fixed

### Verification
- All 5 test scenarios pass as expected
- Unit tests pass with good coverage
- No critical bugs remaining
- Application stable and reliable

**Estimated Time:** 4-6 hours

---

## Milestone 10: Documentation, Deployment & Demo

**Goal:** Prepare for submission with deployment and demo video

### Tasks
- [ ] Complete README.md:
  - Problem statement (in your words)
  - Questions asked and assumptions made
  - What was built
  - How to run locally
  - How verification was done
  - How AI tools were used
  - What would be done next
- [ ] Create architecture diagram (visual)
- [ ] Document API endpoints (with examples)
- [ ] Create installation guide
- [ ] Deploy frontend to Vercel:
  - Configure environment variables
  - Test production build
- [ ] Deploy backend to Render/Railway:
  - Configure environment variables
  - Setup MySQL database
  - Configure file storage
- [ ] Deploy MySQL database (PlanetScale/Railway)
- [ ] Test production deployment
- [ ] Record demo video (3-5 minutes):
  - Show dashboard
  - Upload invoice
  - Review extraction results
  - Show validation
  - Correct data
  - Approve invoice
  - Show history
- [ ] Upload demo to YouTube/Loom
- [ ] Add demo link to README
- [ ] Create GitHub release
- [ ] Final code cleanup
- [ ] Final commit and push

### Deliverables
- Complete documentation
- Live deployed application
- Demo video
- Production-ready codebase

### Verification
- README is comprehensive and clear
- Deployment works without errors
- Demo video clearly shows functionality
- GitHub repository is clean and professional

**Estimated Time:** 4-6 hours

---

## Total Estimated Time

**35-45 hours** of focused development time

This translates to:
- **5-7 days** working full-time (8 hours/day)
- **2-3 weeks** working part-time (3-4 hours/day)
- **1-2 weeks** with AI assistance and experience

---

## Critical Path

The following milestones are on the critical path and must be completed in order:

1. ✅ Milestone 1 (Setup) → **Required for everything**
2. Milestone 2 (Backend) → **Required for data persistence**
3. Milestone 3 (Upload) → **Required for invoice input**
4. Milestone 4 (AI) → **Core feature**
5. Milestone 5 (Validation) → **Core feature**
6. Milestone 6 (Approval) → **Core feature**
7. Milestone 7 (Frontend) → **User interface**

Milestones 8, 9, and 10 can be done in parallel or reordered as needed.

---

## Success Criteria

The project is considered complete when:

✅ All 10 milestones are finished  
✅ Application deployed and accessible  
✅ Demo video recorded and published  
✅ Documentation complete and professional  
✅ All 5 test scenarios pass  
✅ Code is clean and well-organized  
✅ No critical bugs remaining  
✅ Ready for submission  

---

## Risk Mitigation

| Risk | Mitigation Strategy |
|------|---------------------|
| Gemini API quota exceeded | Use free tier carefully, cache results during testing |
| Tesseract OCR accuracy issues | Use preprocessing, test with various scan qualities |
| Complex duplicate logic | Start simple, iterate based on test results |
| Frontend complexity | Use component libraries, keep design minimal but professional |
| Deployment issues | Test locally first, use known hosting platforms |
| Time constraints | Focus on core features, document future enhancements |

---

**Current Status:** Milestone 1 in progress  
**Next Step:** Wait for approval, then proceed to Milestone 2  
**Last Updated:** December 2, 2026
