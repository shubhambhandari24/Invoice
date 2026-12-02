# InvoiceTrust AI - Backend

Spring Boot backend for invoice processing with AI extraction.

## Features

- File upload (PDF, JPG, PNG)
- PDFBox for text-based PDF extraction
- Tesseract OCR for scanned document extraction
- Google Gemini AI for structured data extraction
- Financial validation
- H2 in-memory database
- REST API

## Prerequisites

1. **Java 21** installed
2. **Maven** installed
3. **Tesseract OCR** installed (for scanned document support)
4. **Google Gemini API Key**

### Installing Tesseract OCR

**Windows:**
```
Download from: https://github.com/UB-Mannheim/tesseract/wiki
Install to: C:\Program Files\Tesseract-OCR
Add to PATH
```

**Mac:**
```bash
brew install tesseract
```

**Linux:**
```bash
sudo apt-get install tesseract-ocr
```

### Getting Gemini API Key

1. Go to https://makersuite.google.com/app/apikey
2. Create new API key
3. Copy the key

## Setup

1. **Clone the repository**

2. **Set environment variable:**

Windows (CMD):
```cmd
set GEMINI_API_KEY=your_api_key_here
```

Windows (PowerShell):
```powershell
$env:GEMINI_API_KEY="your_api_key_here"
```

Mac/Linux:
```bash
export GEMINI_API_KEY=your_api_key_here
```

3. **Run the application:**

```bash
cd backend
mvnw spring-boot:run
```

Or on Windows:
```cmd
cd backend
mvnw.cmd spring-boot:run
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/invoices/upload` | Upload and process invoice |
| GET | `/api/invoices` | Get all invoices |
| GET | `/api/invoices/{id}` | Get invoice by ID |
| PUT | `/api/invoices/{id}` | Update invoice |
| POST | `/api/invoices/{id}/approve` | Approve invoice |
| POST | `/api/invoices/{id}/flag` | Flag for review |
| GET | `/api/invoices/health` | Health check |

## Testing with Postman

### Upload Invoice

```
POST http://localhost:8080/api/invoices/upload
Body: form-data
Key: file (type: File)
Value: Select your PDF or image file
```

### Get All Invoices

```
GET http://localhost:8080/api/invoices
```

### Approve Invoice

```
POST http://localhost:8080/api/invoices/1/approve
Body: raw (JSON)
{
  "reviewedBy": "John Doe"
}
```

## H2 Database Console

Access at: http://localhost:8080/h2-console

```
JDBC URL: jdbc:h2:mem:invoicedb
Username: sa
Password: (leave empty)
```

## Configuration

See `application.properties` for configuration options:
- Server port (default: 8080)
- File upload size limit (default: 10MB)
- Upload directory (default: ./uploads)
- Validation tolerance (default: $0.05)

## Troubleshooting

### Tesseract not found
- Make sure Tesseract is installed
- Check PATH environment variable includes Tesseract
- Update `tessdata` path in `DocumentProcessorService.java` if needed

### Gemini API errors
- Verify API key is set correctly
- Check API key has not exceeded quota
- Ensure internet connection is working

### File upload errors
- Check file size is under 10MB
- Verify file type is PDF, JPG, or PNG
- Check `uploads` directory is writable

## Development

Build:
```bash
mvnw clean package
```

Run tests:
```bash
mvnw test
```

## Project Structure

```
backend/
├── src/main/java/com/invoicetrust/
│   ├── InvoiceTrustApplication.java (Main)
│   ├── config/ (Configuration)
│   ├── controller/ (REST endpoints)
│   ├── service/ (Business logic)
│   ├── repository/ (Data access)
│   ├── entity/ (JPA entities)
│   └── dto/ (Data transfer objects)
├── src/main/resources/
│   └── application.properties
└── pom.xml
```
