# Testing Guide - InvoiceTrust AI

## 🚀 Complete Testing Instructions

---

## Prerequisites Check

Before testing, ensure you have:
- [ ] Java 21 installed (`java -version`)
- [ ] Node.js installed (`node --version`)
- [ ] Tesseract OCR installed (`tesseract --version`)
- [ ] Gemini API key ready
- [ ] Both backend and frontend code

---

## Step 1: Start Backend (Terminal 1)

### Windows PowerShell:
```powershell
# Navigate to project
cd C:\Users\shubh\Downloads\Invioce

# Set Gemini API key (GET FROM: https://makersuite.google.com/app/apikey)
$env:GEMINI_API_KEY="your_actual_gemini_api_key_here"

# Navigate to backend
cd backend

# Run backend
.\mvnw.cmd spring-boot:run
```

### Wait for this message:
```
===========================================
InvoiceTrust AI is running!
API: http://localhost:8080
H2 Console: http://localhost:8080/h2-console
===========================================
```

**If you see errors:**
- **Tesseract not found:** Install Tesseract OCR first
- **Port 8080 in use:** Change port in `application.properties`
- **Gemini API error:** Check your API key is correct

---

## Step 2: Start Frontend (Terminal 2 - New Window)

### Windows PowerShell:
```powershell
# Navigate to project
cd C:\Users\shubh\Downloads\Invioce

# Navigate to frontend
cd frontend

# Start frontend dev server
npm run dev
```

### Wait for this message:
```
  VITE v5.x.x  ready in xxx ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: use --host to expose
```

---

## Step 3: Open Browser

Open: **http://localhost:5173**

You should see the **Upload Invoice** page!

---

## 🧪 Test Scenarios

### Test 1: Upload Sample Invoice (Text-based)

1. **Go to Upload Page** (http://localhost:5173)

2. **Create a test invoice** (save as `invoice-1.txt`):
```
INVOICE

ABC Corporation
123 Main Street
New York, NY 10001

Invoice Number: INV-2024-001
Invoice Date: 2024-12-01
Due Date: 2024-12-31

Bill To:
City Council
456 Government Ave
Springfield, IL 62701

ITEMS:
Description          Qty    Price    Amount
Office Supplies      10     $25.00   $250.00
Printer Paper        5      $15.00   $75.00
Toner Cartridges     3      $50.00   $150.00

Subtotal:    $475.00
Tax (5%):    $23.75
TOTAL:       $498.75
```

3. **Save as PDF** (or just drag the .txt file - backend will handle it)

4. **Upload the file:**
   - Drag and drop onto the upload area
   - OR click "Browse Files" and select

5. **Click "Extract Invoice Data with AI"**

6. **Wait for processing** (5-10 seconds)

7. **Expected Result:**
   - Automatically navigates to Review page
   - Shows extracted data:
     - Vendor: ABC Corporation
     - Invoice #: INV-2024-001
     - Total: $498.75
   - Status: **✓ Safe to Approve** (Green)
   - No validation errors

8. **Click "Approve Invoice"**

9. **Expected:** "Invoice approved successfully!" alert

---

### Test 2: Upload Invoice with Error

1. **Create invoice with wrong total** (save as `invoice-error.txt`):
```
INVOICE

XYZ Company
456 Oak Street

Invoice Number: INV-2024-002
Invoice Date: 2024-12-02

ITEMS:
Item A    1    $100.00    $100.00
Item B    2    $50.00     $100.00

Subtotal:    $200.00
Tax (10%):   $20.00
TOTAL:       $250.00
```

**Note:** This is correct. Let me create one with an ERROR:

```
INVOICE

XYZ Company
456 Oak Street

Invoice Number: INV-2024-002
Invoice Date: 2024-12-02

ITEMS:
Item A    1    $100.00    $100.00
Item B    2    $50.00     $100.00

Subtotal:    $200.00
Tax (10%):   $20.00
TOTAL:       $999.99
```

2. **Upload this file**

3. **Expected Result:**
   - Extracts data
   - Status: **⚠ Needs Review** (Yellow)
   - Validation error: "Total amount mismatch..."
   - Shows the calculation error

4. **Try to approve**
   - Should work but warn about issues

---

### Test 3: View All Invoices

1. **Go to Invoice List** (click "View All Invoices" or nav to http://localhost:5173/invoices)

2. **Expected:**
   - See list of uploaded invoices
   - Each shows:
     - Vendor name
     - Invoice number
     - Total amount
     - Status badges
     - Upload date

3. **Click on an invoice**

4. **Expected:**
   - Navigate to Review page
   - See full details

---

### Test 4: Flag Invoice

1. **Go to any invoice review page**

2. **Click "Flag for Review"**

3. **Enter notes** (e.g., "Need to verify vendor details")

4. **Expected:**
   - Status changes to "FLAGGED"
   - Button disabled
   - Notes saved

---

## ✅ Full Test Checklist

### Upload Page
- [ ] Drag and drop works
- [ ] Browse files works
- [ ] File type validation (try uploading .doc → should error)
- [ ] File size validation (try >10MB → should error)
- [ ] Upload button disabled without file
- [ ] Loading spinner shows during upload
- [ ] Error messages display correctly

### Review Page
- [ ] All extracted fields display
- [ ] Validation status shows (Green/Yellow)
- [ ] Line items table renders
- [ ] Financial summary is correct
- [ ] Approve button works
- [ ] Flag button works
- [ ] Back button navigates to list

### Invoice List
- [ ] All invoices display
- [ ] Sorted by date (newest first)
- [ ] Status badges show correctly
- [ ] Click invoice navigates to details
- [ ] Upload button works
- [ ] Empty state shows when no invoices

### API Integration
- [ ] Upload endpoint works
- [ ] Get all invoices works
- [ ] Get invoice by ID works
- [ ] Approve endpoint works
- [ ] Flag endpoint works

---

## 🔍 Debugging Tips

### Backend not starting?
```powershell
# Check Java version
java -version

# Check if port 8080 is free
netstat -ano | findstr :8080

# Check Gemini API key is set
echo $env:GEMINI_API_KEY
```

### Frontend not starting?
```powershell
# Check Node version
node --version

# Reinstall dependencies
npm install

# Clear cache and restart
npm cache clean --force
npm run dev
```

### Upload fails?
- Check backend is running
- Check CORS configuration
- Check browser console for errors (F12)
- Verify API key is set correctly

### OCR not working?
- Install Tesseract: https://github.com/UB-Mannheim/tesseract/wiki
- Verify installation: `tesseract --version`
- Check tessdata path in `DocumentProcessorService.java`

---

## 📊 Expected Performance

| Operation | Expected Time |
|-----------|---------------|
| Upload file | < 1 second |
| PDF text extraction | 1-2 seconds |
| OCR extraction | 3-5 seconds |
| Gemini AI extraction | 5-10 seconds |
| Validation | < 1 second |
| Total processing | 7-15 seconds |

---

## 🎥 Demo Video Recording

### What to show (3-5 minutes):

1. **Introduction** (30 sec)
   - Show application homepage
   - Explain the problem it solves

2. **Upload Invoice** (1 min)
   - Drag and drop file
   - Show processing
   - Navigate to review page

3. **Review Extracted Data** (1 min)
   - Point out all extracted fields
   - Show validation status
   - Explain line items and totals

4. **Approve Invoice** (30 sec)
   - Click approve button
   - Show success message

5. **Invoice List** (30 sec)
   - Show all invoices
   - Point out status badges
   - Navigate to details

6. **Show Error Handling** (30 sec)
   - Upload invoice with error
   - Show validation warnings

7. **Conclusion** (30 sec)
   - Summary of features
   - Mention technologies used

---

## 📝 Test Results Documentation

After testing, document:

1. **What worked:**
   - List successful tests
   - Note any impressive features

2. **What didn't work:**
   - Any bugs found
   - Any errors encountered

3. **Performance:**
   - Upload times
   - Processing times
   - Any slowdowns

4. **User Experience:**
   - Is it intuitive?
   - Any confusing parts?
   - Suggestions for improvement

---

## 🎯 Success Criteria

Application is ready when:
- ✅ All 3 pages load correctly
- ✅ File upload works
- ✅ AI extraction works
- ✅ Validation works
- ✅ Approve/Flag works
- ✅ Invoice list works
- ✅ No critical errors
- ✅ Demo video recorded

---

**Happy Testing!** 🚀

If you encounter any issues, check the console logs:
- Backend: Terminal 1 output
- Frontend: Browser console (F12 → Console)
- Database: http://localhost:8080/h2-console
