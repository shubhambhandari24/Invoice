# SmartDocs Developer Challenge: [Your Name]

> **InvoiceTrust AI** — An AI-assisted invoice extraction and deterministic validation web tool built for a city council accounts payable team.

---

## The problem, in my words

A city council's accounts payable team receives hundreds of supplier invoices every week as text PDFs and scanned images. Clerks manually retype vendor names, invoice numbers, dates, line items, and totals into their payment system—which is slow, error-prone, and recently caused the same invoice to be paid twice.

**InvoiceTrust AI** automates the tedious reading step while keeping humans in control of financial decisions:
* **AI extracts** structured fields from PDFs and scanned images (`Gemini 3.5 Flash Lite`).
* **Deterministic backend rules validate** required fields, line-item math, tax + subtotal = total, and duplicate invoices (`BigDecimal` precision).
* **Clerks review, edit, flag, or approve** only after seeing clear status badges (`Safe to Approve` vs. `Needs Review`) and exact validation explanations.

---

## Questions I asked (and the answers), and questions I'd still ask

### Questions & Constraints Considered (MVP)
Because direct council stakeholders were unavailable during the build, I documented key operational questions and stated explicit MVP assumptions in [documentation/QUESTIONS_AND_ASSUMPTIONS.md](./documentation/QUESTIONS_AND_ASSUMPTIONS.md):
* **Document formats & volume:** What mix of native PDFs vs. scanned images arrives weekly? → *Assumed PDF, JPG, JPEG, PNG up to 10 MB.*
* **Duplicate prevention:** What defines a duplicate (exact invoice number vs. amended invoice) and should approval be blocked? → *Assumed exact duplicate = same vendor + same invoice number (case-insensitive); possible duplicate = same vendor + amount + invoice date. Both block approval.*
* **Required fields & tolerances:** Which fields are mandatory before payment, and what rounding tolerance is acceptable? → *Assumed vendor name, invoice number, invoice date, and positive total amount are mandatory; `±$0.05` rounding tolerance.*
* **Workflow & authority:** Is approval single-level by any clerk? → *Assumed single-level clerk review with audit fields (`reviewedBy`, `reviewNotes`).*

### Questions I'd Still Ask the Council
1. Should invoices above a threshold (e.g., `$10,000`) require two-step supervisor sign-off or PO-number matching?
2. Which finance/ERP system (CSV export, webhook, or direct API) should approved invoices flow into?
3. How should legitimate credit notes or amended invoices reusing an invoice number be handled?
4. What document retention period and access controls are required by municipal audit policy?

---

## Assumptions I made

1. **AI never auto-approves:** AI extraction is treated as untrusted input; deterministic Java rules (`BigDecimal`) decide `SAFE_TO_APPROVE` vs. `NEEDS_REVIEW`, and a human clerk triggers approval.
2. **Never invent missing fields:** Extraction prompts instruct Gemini to return `null` when fields are missing rather than guessing.
3. **Resilient scan handling:** Local Tesseract OCR is optional—when a PDF has no embedded text or an image is uploaded, the backend sends the document directly to Gemini multimodal (`inlineData`).
4. **Demo persistence:** The MVP uses Spring Data JPA with an in-memory H2 database (`jdbc:h2:mem:invoicedb`) for zero-setup local and containerized runs (swap to PostgreSQL/MySQL via `spring.datasource.*` for persistent production).

---

## What I built and how to run it

### Architecture & Tech Stack
* **Frontend (`frontend/`):** React 19, TypeScript, Vite 8, Tailwind CSS v4 (`@tailwindcss/vite`), React Router 7, Axios.
  * **Upload Page (`/`):** Drag-and-drop or file picker (`.pdf`, `.jpg`, `.jpeg`, `.png`, max 10 MB).
  * **Review Page (`/review/:id`):** Shows extracted metadata, line items, financial summary, validation warnings, **Edit Extracted Fields** (with `Save & Re-validate`), **Approve Invoice** (blocked when issues exist), and **Flag for Review** with notes.
  * **Invoice List (`/invoices`):** Displays all uploaded invoices sorted newest-first with validation & approval badges.
* **Backend (`backend/`):** Java 21, Spring Boot 3.2.0, Spring Data JPA, H2, Apache PDFBox 3.0.1, WebFlux `WebClient` calling Google Gemini (`gemini-3.5-flash-lite`).
  * `POST /api/invoices/upload` — extract text/vision, run Gemini extraction + validation, save record
  * `GET /api/invoices` & `GET /api/invoices/{id}` — list & inspect invoices
  * `PUT /api/invoices/{id}` — save clerk corrections and re-run validation
  * `POST /api/invoices/{id}/approve` & `POST /api/invoices/{id}/flag` — workflow actions
  * `GET /api/invoices/health` — health check

### Run Locally

**1. Start Backend (PowerShell / Terminal 1):**
```powershell
cd backend
$env:JAVA_HOME="C:\Program Files\Java\jdk-24"   # or path to JDK 21+
$env:GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
.\mvnw.cmd spring-boot:run
```
Backend runs at `http://localhost:8080`.

**2. Start Frontend (Terminal 2):**
```powershell
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`.

### Deployment Configuration Included
* **Frontend (Vercel):** Configured with `frontend/vercel.json` (SPA rewrites) and `VITE_API_BASE_URL` env var.
* **Backend (Render Docker):** Configured with `backend/Dockerfile`, `render.yaml`, dynamic `${PORT:8080}`, and `CORS_ALLOWED_ORIGINS`.

### Known Limits
* In-memory H2 resets stored invoices when the backend restarts (and on Render free-tier sleep).
* Duplicate detection compares against invoices currently stored in the database; matching line-item editing in the UI is not yet supported (header & financial summary fields are editable).
* Single-user clerk identity (`Accounts Clerk`) without login/RBAC authentication yet.

---

## How I checked it works

Tested end-to-end with 5+ synthetic invoices in [test-data/](./test-data) (full details in [documentation/VERIFICATION_LOG.md](./documentation/VERIFICATION_LOG.md)):
1. **Clean PDF (`sample-invoice.pdf` & `01-clean-invoice.pdf`):** Extracted all header fields, line items, and totals accurately → `SAFE_TO_APPROVE`.
2. **Duplicate PDF (`02-duplicate-invoice.pdf`):** Verified `ValidationService` flags duplicate `(vendorName, invoiceNumber)` and blocks approval.
3. **Math Mismatch PDF (`03-math-mismatch.pdf`):** Subtotal `$250.00 + Tax $25.00 = $275.00` vs. `$345.00` printed total → flagged `NEEDS_REVIEW` with exact difference (`$70.00`) and disabled Approve button.
4. **Missing Fields PDF (`04-missing-fields.pdf`):** Returned `null` (not hallucinated) for missing invoice number & date → flagged `NEEDS_REVIEW`.
5. **Messy Scanned Image (`05-messy-scanned-invoice.png`):** Tilted (`-2.2°`), noisy PNG scan with `RECEIVED` stamp → Gemini Vision extracted vendor, invoice #, date, all 3 line items, and `$963.00` total cleanly (correctly left unprinted `Due Date` as `Not extracted`).

Build checks also verified:
* `npm run lint` (`oxlint`): `0 warnings, 0 errors`
* `npm run build` (`tsc -b && vite build`): passed
* `.\mvnw.cmd package -DskipTests`: passed

---

## How I used AI tools

* Used an AI coding agent (**Antigravity**) for scaffolding, debugging, and verification:
  * Diagnosed and fixed Tailwind CSS v4 + Vite 8 integration (`@tailwindcss/vite`).
  * Diagnosed JDK 24 + Lombok compatibility, PDFBox 3.0.1 API changes, retired Gemini `gemini-pro` endpoints, and a swallowed exception in `approveInvoice`.
  * Implemented duplicate detection, Gemini multimodal scan fallback, editable review fields, and deployment configs (`Dockerfile`, `render.yaml`, `vercel.json`).
  * Generated synthetic PDF and tilted-scan PNG test cases and verified UI rendering via browser automation.
* **Human verification:** Manually reviewed all diffs, verified every validation rule (`BigDecimal` math, duplicate blocking, approval guard), and tested live invoice uploads in the browser.

---

## What I'd do next with more time

1. Switch H2 in-memory storage to persistent PostgreSQL + S3/R2 document storage with PDF/image side-by-side preview on the Review page.
2. Add inline editing for individual line items and a side-by-side original-vs-edited audit diff.
3. Add authentication & role-based approval limits (e.g., supervisor sign-off above `$10,000`).
4. Add CSV / accounting ERP export for approved invoices and automated Spring Boot JUnit/MockMvc + Playwright integration tests.

---

## Demo: [Add your 3–5 minute video link or live Vercel URL here]
