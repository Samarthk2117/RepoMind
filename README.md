# DevPilot

DevPilot indexes GitHub repositories in PostgreSQL/pgvector and lets you ask questions about their code with Gemini.

## Run locally on Windows

Requirements: Java 21, Node.js, and Docker Desktop.

1. Create a Gemini API key in [Google AI Studio](https://aistudio.google.com/apikey).
2. Copy `backend/.env.example` to `backend/.env` and fill in the Gemini key, local sign-in password, and encryption secrets. Spring does not load `.env` automatically; the included PowerShell launcher loads it for you.
3. Add a GitHub fine-grained personal access token to `GITHUB_TOKEN` if you want to browse and index repositories. Grant repository metadata and contents read access. DevPilot does not use GitHub OAuth.
4. From the repository root, start PostgreSQL:

   ```powershell
   docker compose up -d
   ```

5. In a second terminal, start the backend:

   ```powershell
   cd backend
   Copy-Item .env.example .env
   # Edit .env, then:
   .\run-local.ps1
   ```

6. In a third terminal, start the frontend:

   ```powershell
   cd client
   npm ci
   npm run dev
   ```

7. Open [http://localhost:3000](http://localhost:3000). Sign in with `APP_AUTH_USERNAME` and `APP_AUTH_PASSWORD` from `backend/.env` (username defaults to `devpilot`).

Set `APP_TOKEN_ENCRYPTOR_SALT` to 16 hexadecimal characters. PowerShell can generate one with:

```powershell
[Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(8))
```

Gemini is used for both chat and code embeddings through Spring AI's Google GenAI integrations. The pgvector schema uses Gemini's 768-dimensional embedding output. If you already created vectors with a different embedding model, use a fresh local database volume before indexing again.
