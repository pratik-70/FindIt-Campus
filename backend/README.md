# ReclaimAI Backend

Node.js / Express REST API server providing authentication verification, item storage orchestration, and Gemini AI semantic similarity matching for lost and found campus items.

## Setup Instructions

1. Install dependencies:
   ```bash
   npm install
   ```
2. Configure environment variables in `.env` (refer to `.env.example`).
3. Add your Firebase Admin SDK service account JSON file to `src/config/serviceAccountKey.json`.
4. Run the server:
   ```bash
   npm run dev
   ```
