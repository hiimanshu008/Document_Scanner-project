# Intelligent Document Scanner & Summarizer (Backend)

## Run locally
- Requirements: Java 17, Maven, MongoDB
- Configuration is via environment variables (no secrets in source):
  - `MONGODB_URI` (default: mongodb://localhost:27017/doc-scanner)
  - `MONGODB_DB` (default: doc-scanner)
  - `PORT` (default: 8080)
  - `LOG_LEVEL` (default: INFO)
  - `UPLOAD_DIR` (default: uploads)
  - `FRONTEND_URL` (default: http://localhost:5173)
  - `SPRINGDOC_ENABLED` (default: true)
  - `GEMINI_API_BASE` (default: https://generativelanguage.googleapis.com)
  - `GEMINI_API_KEY` (required for AI features)
  - `GEMINI_TEXT_MODEL` (default: gemini-2.5-pro)
  - `GEMINI_VISION_MODEL` (default: gemini-2.5-flash)
  - `JWT_SECRET` (required; at least 32 bytes)
  - `JWT_EXPIRATION_MS` (default: 604800000)
  - `GOOGLE_CLIENT_ID` (optional: for Google OAuth login)
  - `GOOGLE_CLIENT_SECRET` (optional: for Google OAuth login)

Set env vars before starting the app:

Windows (PowerShell)

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/doc-scanner"
$env:GEMINI_API_KEY = "<your-gemini-key>"
$env:JWT_SECRET = "<your-32+byte-secret>"
mvn spring-boot:run
```

Linux/macOS (bash/zsh)

```bash
export MONGODB_URI=mongodb://localhost:27017/doc-scanner
export GEMINI_API_KEY=<your-gemini-key>
export JWT_SECRET=<your-32+byte-secret>
mvn spring-boot:run
```

```bash
mvn spring-boot:run
```

## REST Endpoints
- POST `/api/documents/upload` (multipart `file`)
- GET `/api/documents`
- GET `/api/documents/{id}`
- POST `/api/documents/{id}/ocr`
- POST `/api/documents/{id}/summarize`

Swagger UI at `/swagger` once app is running.

## Notes
- Gemini calls are minimal; you should parse responses to extract the OCR text and summary/category JSON.
- Storage abstraction allows swapping to S3 later.
- Do not commit secrets. Configure them only via environment variables as shown above.

Security tip: If any keys were previously committed, rotate them in the provider dashboard before publishing the repo.

## Using Postman

Base setup

- Set a Postman environment variable `baseUrl` = `http://localhost:8080`.
- Optionally define `docId` after upload.

1. Upload a document/image

- Method: POST
- URL: {{baseUrl}}/api/documents/upload
- Body: form-data
  - Key: `file` (Type: File) -> choose an image (JPG/PNG) or scanned document image
- Expected 200 response example:
```json
{
  "id": "6640f2...",
  "fileName": "invoice.jpg",
  "filePath": "uploads/uuid.jpg",
  "status": "uploaded"
}
```
- Tests tab (optional): store `id` to environment
```javascript
const id = pm.response.json().id;
pm.environment.set("docId", id);
```

2. Trigger OCR processing

- Method: POST
- URL: {{baseUrl}}/api/documents/{{docId}}/ocr
- Expected 200 response includes `rawText` and `status`:
```json
{
  "id": "{{docId}}",
  "rawText": "...extracted text...",
  "status": "completed"
}
```

3. Trigger AI summarization

- Method: POST
- URL: {{baseUrl}}/api/documents/{{docId}}/summarize
- Expected 200 response includes `summary` (and later `category` when parsing is added):
```json
{
  "id": "{{docId}}",
  "summary": "...AI generated summary..."
}
```

4. Get a single document

- Method: GET
- URL: {{baseUrl}}/api/documents/{{docId}}

5. List all documents

- Method: GET
- URL: {{baseUrl}}/api/documents

Windows PDF demo (end‑to‑end)

- Example local file path: `C:\Users\hiima\Downloads\Himanshu_proj.pdf`
- In Postman, you do not paste the path into JSON. Instead, use Body -> form-data and select the file from that path.

1. Upload a document/image

- Method: POST
- URL: {{baseUrl}}/api/documents/upload
- Body: form-data
  - Key: `file` (Type: File) -> choose an image (JPG/PNG) or scanned document image
  - For a PDF on Windows, pick `C:\Users\hiima\Downloads\Himanshu_proj.pdf`
- Expected 200 response example:
```json
{
  "id": "6640f2...",
  "fileName": "invoice.jpg",
  "filePath": "uploads/uuid.jpg",
  "status": "uploaded"
}
```
- Tests tab (optional): store `id` to environment
```javascript
const id = pm.response.json().id;
pm.environment.set("docId", id);
```

2. Trigger OCR processing

- Method: POST
- URL: {{baseUrl}}/api/documents/{{docId}}/ocr
- Expected 200 response includes `rawText` and `status`:
```json
{
  "id": "{{docId}}",
  "rawText": "...extracted text...",
  "status": "completed"
}
```

3. Trigger AI summarization

- Method: POST
- URL: {{baseUrl}}/api/documents/{{docId}}/summarize
- Expected 200 response includes `summary` (and later `category` when parsing is added):
```json
{
  "id": "{{docId}}",
  "summary": "...AI generated summary..."
}
```

4. Get a single document

- Method: GET
- URL: {{baseUrl}}/api/documents/{{docId}}

5. List all documents

- Method: GET
- URL: {{baseUrl}}/api/documents

Sample cURL equivalents

```bash
# Upload
curl -F "file=@/path/to/image.jpg" {{baseUrl}}/api/documents/upload

# OCR
curl -X POST {{baseUrl}}/api/documents/<ID>/ocr

# Summarize
curl -X POST {{baseUrl}}/api/documents/<ID>/summarize

# Get by ID
curl {{baseUrl}}/api/documents/<ID>

# List
curl {{baseUrl}}/api/documents
```

Swagger/OpenAPI

- Swagger UI is also available when the app is running. Default path: `/swagger-ui.html`.
