import type { StoryResponse, MagicWord } from "./types";

// ── Public API ────────────────────────────────────────────────────────────────

/**
 * Parses raw model output into a validated StoryResponse.
 *
 * Pipeline:
 *   1. Strip markdown fences and surrounding prose
 *   2. Extract the first complete {...} block
 *   3. Attempt to repair common JSON defects (trailing commas)
 *   4. Validate the contract (non-empty title/story, exactly 3 magicWords)
 *   5. Trim fields to their maximum lengths
 *
 * Throws a descriptive Error on any unrecoverable failure — callers should
 * catch and fall back to buildFallbackStory().
 */
export function parseStoryResponse(raw: string): StoryResponse {
  const extracted = extractJsonBlock(raw);
  const repaired = repairJson(extracted);
  const parsed = parseJson(repaired);
  return validateContract(parsed);
}

// ── Step 1: strip fences and extract the JSON block ──────────────────────────

function extractJsonBlock(raw: string): string {
  // Remove markdown code fences that some models add despite instructions.
  // Handles ```json ... ```, ``` ... ```, and single-line variants.
  let s = raw
    .replace(/^```(?:json)?\s*/im, "")
    .replace(/\s*```\s*$/im, "")
    .trim();

  // If there is prose before or after the JSON object, extract the first
  // complete {...} block by finding the outermost braces.
  const start = s.indexOf("{");
  const end = s.lastIndexOf("}");

  if (start === -1 || end === -1 || end <= start) {
    throw new Error(`No JSON object found in model output. Raw (first 200 chars): ${raw.slice(0, 200)}`);
  }

  return s.slice(start, end + 1);
}

// ── Step 2: repair common defects ────────────────────────────────────────────

function repairJson(s: string): string {
  // Trailing commas before } or ] — e.g. `"meaning": "..."  ,  }`
  // This is the most common defect from instruction-tuned models.
  return s.replace(/,\s*([}\]])/g, "$1");
}

// ── Step 3: parse ─────────────────────────────────────────────────────────────

function parseJson(s: string): unknown {
  try {
    return JSON.parse(s);
  } catch (e) {
    throw new Error(`JSON.parse failed after repair: ${(e as Error).message}. Input (first 300 chars): ${s.slice(0, 300)}`);
  }
}

// ── Step 4 + 5: validate contract and trim ────────────────────────────────────

const MAX_TITLE_LENGTH = 100;
const MAX_STORY_LENGTH = 2000;

function validateContract(parsed: unknown): StoryResponse {
  if (typeof parsed !== "object" || parsed === null || Array.isArray(parsed)) {
    throw new Error("Parsed value is not a JSON object");
  }

  const obj = parsed as Record<string, unknown>;

  // title
  if (typeof obj.title !== "string" || obj.title.trim().length === 0) {
    throw new Error("Contract violation: 'title' is missing or empty");
  }

  // story
  if (typeof obj.story !== "string" || obj.story.trim().length === 0) {
    throw new Error("Contract violation: 'story' is missing or empty");
  }

  // magicWords — must be an array
  if (!Array.isArray(obj.magicWords)) {
    throw new Error("Contract violation: 'magicWords' is not an array");
  }

  // Repair: if the model returned more than 3 entries, keep only the first 3.
  // If fewer than 3, we cannot repair meaningfully — throw so the caller falls back.
  if (obj.magicWords.length < 3) {
    throw new Error(`Contract violation: 'magicWords' has ${obj.magicWords.length} entries, need exactly 3`);
  }

  const rawWords = obj.magicWords.length > 3
    ? obj.magicWords.slice(0, 3)   // repair: trim excess entries
    : obj.magicWords;

  const magicWords = rawWords.map((mw: unknown, i: number): MagicWord => {
    if (typeof mw !== "object" || mw === null || Array.isArray(mw)) {
      throw new Error(`magicWords[${i}] is not an object`);
    }
    const m = mw as Record<string, unknown>;

    if (typeof m.word !== "string" || m.word.trim().length === 0) {
      throw new Error(`magicWords[${i}].word is missing or empty`);
    }
    if (typeof m.meaning !== "string" || m.meaning.trim().length === 0) {
      throw new Error(`magicWords[${i}].meaning is missing or empty`);
    }

    return {
      word: m.word.trim(),
      meaning: m.meaning.trim(),
    };
  }) as [MagicWord, MagicWord, MagicWord];

  return {
    title: obj.title.trim().slice(0, MAX_TITLE_LENGTH),
    story: obj.story.trim().slice(0, MAX_STORY_LENGTH),
    magicWords,
  };
}
