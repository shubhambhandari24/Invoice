# Quick Setup Instructions

## Step 1: Install Prerequisites

### Java 21
Check if installed:
```bash
java -version
```

If not installed, download from: https://adoptium.net/

### Tesseract OCR (Required for scanned invoices)

**Windows:**
1. Download: https://github.com/UB-Mannheim/tesseract/wiki
2. Install to: `C:\Program Files\Tesseract-OCR`
3. Add to system PATH

**Mac:**
```bash
brew install tesseract
```

**Linux:**
```bash
sudo apt-get update
sudo apt-get install tesseract-ocr
```

Verify installation:
```bash
tesseract --version
```

## Step 2: Get Gemini API Key

1. Go to: https://makersuite.google.com/app/apikey
2. Click "Create API Key"
3. Copy your API key

## Step 3: Set Environment Variable

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY="your_api_key_here"
```

**Mac/Linux:**
```bash
export GEMINI_API_KEY="your_api_key_here"
```

## Step 4: Run Backend

**Windows:**
```cmd
cd backend
mvnw.cmd spring-boot:run
```

**Mac/Linux:**
```bash
cd backend
./mvnw spring-boot:run
```

## Step 5: Verify It's Running

Open browser: http://localhost:8080/api/invoices/health

Should see: `{"success":true,"message":"API is running","data":"OK",...}`

## Troubleshooting

### "Tesseract not found"
- Verify Tesseract is installed: `tesseract --version`
- Check PATH includes Tesseract directory
- Restart terminal after installation

### "Gemini API key not configured"
- Make sure environment variable is set in the SAME terminal where you run the app
- Try setting it again: `$env:GEMINI_API_KEY="your_key"`

### Port 8080 already in use
- Change port in `application.properties`: `server.port=8081`
- Or kill process using port 8080

## Testing Upload with cURL

```bash
curl -X POST http://localhost:8080/api/invoices/upload \
  -F "file=@path/to/your/invoice.pdf"
```

## Next Steps

After backend is running:
1. Test with Postman (see backend/README.md)
2. Build the React frontend
3. Test full workflow
