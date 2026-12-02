# Verification and Testing Log

This document records the real test runs, verification results, AI extraction behavior (including what was missed or caught), and issues resolved while building **InvoiceTrust AI**.

---

## 1. End-to-End Test Invoices (5+ Cases Including Messy Scans)

| # | Test File | Scenario | Extracted Result | Validation Outcome | How We Checked / Notes |
|---|---|---|---|---|---|
| 1 | `sample-invoice.pdf` | Clean text-based PDF (`ABC Corporation`) | Vendor, `INV-2024-001`, dates (`2024-12-01` / `2024-12-31`), 3 line items, Subtotal `$475.00`, Tax `$23.75`, Total `$498.75` | `SAFE_TO_APPROVE` | Uploaded via React UI; inspected extracted fields, line items, and totals on `/review/:id`. |
| 2 | `test-data/02-duplicate-invoice.pdf` (and `01-clean-invoice.pdf`) | Clean vs. Duplicate invoice (`Metro Stationery Ltd`, `INV-2026-101`) | Extracted `Metro Stationery Ltd`, `INV-2026-101`, `2026-11-15` / `2026-12-15`, 3 line items, `$600.00 + $48.00 = $648.00` | First upload in H2 session: `SAFE_TO_APPROVE`; second upload with same vendor + invoice #: `NEEDS_REVIEW` (duplicate blocked) | Observed that H2 in-memory storage resets on backend restart; uploading `01-clean-invoice.pdf` after `02-duplicate-invoice.pdf` in the same session verifies duplicate detection (`checkForDuplicates` in `ValidationService`). |
| 3 | `test-data/03-math-mismatch.pdf` | Financial calculation error (`Apex Municipal Maintenance Co.`, `AM-9042`) | Extracted Subtotal `$250.00`, Tax `$25.00`, Total `$345.00` | `NEEDS_REVIEW` — *"Total amount mismatch: Subtotal ($250.00) + Tax ($25.00) = $275.00, but invoice total is $345.00 (difference: $70.00)"* | Verified **Approve Invoice** button is disabled in UI and backend rejects approval until corrected via **Edit Extracted Fields** or flagged. |
| 4 | `test-data/04-missing-fields.pdf` | Incomplete statement missing invoice # & date (`QuickFix Plumbing Services`) | Extracted Vendor, 2 line items, `$285.00`; `Invoice Number` and `Invoice Date` shown as `Not extracted` | `NEEDS_REVIEW` — *"Missing invoice number"*, *"Missing invoice date"* | Confirmed AI returned `null` instead of inventing missing identifiers; **Approve Invoice** disabled until clerk enters missing data or flags. |
| 5 | `test-data/05-messy-scanned-invoice.png` | Tilted (`-2.2°`), noisy PNG scan with red `RECEIVED` stamp (`GREENVALE LANDSCAPING & PARKS`) | Extracted via Gemini Vision (`inlineData`): `GREENVALE LANDSCAPING & PARKS`, `GV-2026-88B`, `2026-11-28`, 3 line items, `$900.00 + $63.00 = $963.00` | `SAFE_TO_APPROVE` (`Due Date: Not extracted` since absent on scan) | Verified Gemini multimodal extraction works without local Tesseract OCR; confirmed clerk can still manually review or add due date via **Edit Extracted Fields**. |

---

## 2. What the Tool Got Wrong / Edge Cases Caught & Fixed

| # | Area | Issue Found During Testing | Fix Applied |
|---|---|---|---|
| 1 | Frontend Styling | Tailwind CSS v4 (`@import "tailwindcss";`) was uncompiled because `@tailwindcss/vite` was missing and a stale Vite process held port `5173` | Installed `@tailwindcss/vite`, registered `tailwindcss()` in `frontend/vite.config.ts`, verified compiled CSS & UI in browser |
| 2 | Backend Build (JDK 24) | Missing `mvnw`/`mvnw.cmd`, Lombok `1.18.30` incompatible with JDK 24, and PDFBox `PDDocument.load(InputStream)` removed in 3.0.1 | Added Apache Maven Wrapper 3.2.0, upgraded Lombok to `1.18.38` with explicit annotation processor path, updated to `Loader.loadPDF(file.getBytes())` |
| 3 | Gemini API Endpoint | Legacy `gemini-pro` returned `404 Not Found` and `?key=` exposed the API key in error messages | Switched to `gemini-3.5-flash-lite` (configurable via `GEMINI_MODEL`), moved key to `x-goog-api-key` header, enabled `responseMimeType: application/json` |
| 4 | Scanned Images / PDFs | Local Tesseract OCR failed when Tesseract was not installed on Windows | Added Gemini multimodal `inlineData` fallback in `DocumentProcessorService` + `GeminiExtractionService` |
| 5 | Approval Safety | `InvoiceService.approveInvoice` threw the validation-block `RuntimeException` inside a `try/catch (Exception e)` block that swallowed it | Moved the `if (!issues.isEmpty()) throw ...` check outside `try/catch` and disabled the Approve button in `ReviewPage.tsx` when issues exist |
| 6 | Duplicate Detection | `InvoiceRepository.findByVendorNameAndInvoiceNumber` existed but was never called | Added case-insensitive exact + possible duplicate checks in `ValidationService.checkForDuplicates` |
| 7 | Production Deployment | Hardcoded `localhost:8080` in `api.ts` and `@CrossOrigin` in `InvoiceController.java` | Switched to `VITE_API_BASE_URL`, `CORS_ALLOWED_ORIGINS` via `WebConfig`, `${PORT:8080}`, `backend/Dockerfile`, `render.yaml`, and `frontend/vercel.json` |

---

## 3. Build & Static Checks Verified

* **Frontend lint (`npm run lint` / `oxlint`):** `0 warnings, 0 errors`
* **Frontend build (`npm run build` / `tsc -b && vite build`):** Passed cleanly
* **Backend build (`.\mvnw.cmd compile -o` / `package -DskipTests`):** Passed cleanly
* **Security checks:**
  * Gemini API key is stored only on the backend (`GEMINI_API_KEY` env var) and sent via `x-goog-api-key` header (not in URLs or frontend code).
  * File uploads validate both extension/MIME type (`.pdf`, `.jpg`, `.jpeg`, `.png`) and max size (`10 MB`).
  * `.gitignore` excludes `.env`, `uploads/`, `node_modules/`, and `target/`.
