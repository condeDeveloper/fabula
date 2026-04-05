/**
 * Fabula Story Worker
 *
 * POST /v1/story/generate
 *   Body: { childName: string, age: number, theme: string }
 *   Response: { title: string, story: string, magicWords: [MagicWord × 3] }
 *
 * TODO(production hardening — do before going live):
 *   1. Add an authentication header check (e.g., shared secret or JWT)
 *   2. Restrict CORS origin to your app's domain
 *   3. Add rate limiting (Cloudflare Rate Limiting product or a KV-backed counter)
 *   4. Enable Wrangler secrets for any keys: `wrangler secret put SECRET_NAME`
 */

import type { Env, StoryResponse } from "./types";
import { validateRequest } from "./validation";
import { buildSystemPrompt, buildUserPrompt } from "./prompt";
import { parseStoryResponse } from "./storyParser";
import { buildFallbackStory } from "./fallback";

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method === "OPTIONS") {
      return corsResponse(new Response(null, { status: 204 }));
    }

    const url = new URL(request.url);

    if (url.pathname === "/v1/story/generate" && request.method === "POST") {
      return corsResponse(await handleGenerate(request, env));
    }

    return corsResponse(json({ error: "Not found" }, 404));
  },
} satisfies ExportedHandler<Env>;

// ── Handler ───────────────────────────────────────────────────────────────────

async function handleGenerate(request: Request, env: Env): Promise<Response> {
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return json({ error: "Corpo da requisição inválido (JSON esperado)" }, 400);
  }

  const validation = validateRequest(body);
  if (!validation.ok) {
    return json({ error: "Dados inválidos", details: validation.errors }, 400);
  }

  const req = validation.data;

  let story: StoryResponse;
  try {
    story = await generateWithAI(env.AI, req);
  } catch (err) {
    console.error("AI generation failed, using fallback:", err);
    story = buildFallbackStory(req);
  }

  return json(story, 200);
}

// ── AI call ───────────────────────────────────────────────────────────────────

async function generateWithAI(
  ai: Ai,
  req: import("./types").StoryRequest
): Promise<StoryResponse> {
  const response = await ai.run(
    "@cf/meta/llama-3.1-8b-instruct" as Parameters<typeof ai.run>[0],
    {
      messages: [
        { role: "system", content: buildSystemPrompt() },
        { role: "user",   content: buildUserPrompt(req) },
      ],
      max_tokens: 600,
      temperature: 0.75,
    }
  );

  const raw = (response as { response?: string }).response;
  if (!raw) {
    throw new Error("Empty AI response");
  }

  // parseStoryResponse throws on unrecoverable failures → caller uses fallback
  return parseStoryResponse(raw);
}

// ── Helpers ───────────────────────────────────────────────────────────────────

function json(data: unknown, status: number): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

function corsResponse(response: Response): Response {
  const headers = new Headers(response.headers);
  // TODO(production): replace "*" with your actual domain
  headers.set("Access-Control-Allow-Origin", "*");
  headers.set("Access-Control-Allow-Methods", "POST, OPTIONS");
  headers.set("Access-Control-Allow-Headers", "Content-Type");
  return new Response(response.body, { status: response.status, headers });
}
