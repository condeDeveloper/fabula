# Fabula Worker

Cloudflare Worker that generates personalized bedtime stories using Workers AI.

## Endpoint

```
POST /v1/story/generate
Content-Type: application/json

{
  "childName": "Sofia",
  "age": 5,
  "theme": "a brave little dragon"
}
```

**Response (200)**

```json
{
  "title": "Sofia and the Brave Little Dragon",
  "story": "...",
  "magicWords": [
    { "word": "courageous", "meaning": "being brave even when things feel scary" },
    { "word": "glimmering", "meaning": "shining softly with a gentle light" },
    { "word": "quest",      "meaning": "a special journey to find something important" }
  ]
}
```

**Error (400)**

```json
{
  "error": "Validation failed",
  "details": [{ "field": "age", "message": "age must be between 2 and 8" }]
}
```

## Local development

```bash
npm install
npm run dev
```

The dev server starts at `http://localhost:8787`. The `AI` binding is stubbed automatically by Wrangler in dev mode.

## Deploy

```bash
npm run deploy
```

Wrangler will prompt for account authentication on first run.

## AI model

Uses `@cf/meta/llama-3.1-8b-instruct` via the `AI` binding declared in `wrangler.toml`. The binding incurs [Workers AI usage costs](https://developers.cloudflare.com/workers-ai/platform/pricing/).

To swap the model, change the model ID in `src/index.ts → generateWithAI`.

## Fallback behavior

If the AI call fails for any reason (timeout, invalid JSON, contract violation), the worker returns a locally-generated story from `src/fallback.ts`. The fallback story has the same JSON shape and the Android app cannot distinguish it from an AI response.

## Production hardening checklist

Before going live, address every `TODO(production)` comment in the code:

- [ ] Add request authentication (shared secret header or JWT)
- [ ] Restrict `Access-Control-Allow-Origin` to your domain
- [ ] Add rate limiting to prevent abuse
- [ ] Store any secrets with `wrangler secret put <NAME>` — never in `wrangler.toml`
- [ ] Set up Cloudflare Logpush or tail logs: `wrangler tail`
