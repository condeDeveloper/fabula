// ── Request / Response contracts ──────────────────────────────────────────────

export interface StoryRequest {
  childName: string;
  age: number;
  theme: string;
}

export interface MagicWord {
  word: string;
  meaning: string;
}

/** The exact JSON shape sent back to Android and stored in Room. */
export interface StoryResponse {
  title: string;
  story: string;
  magicWords: [MagicWord, MagicWord, MagicWord]; // always exactly 3
}

// ── Environment bindings ───────────────────────────────────────────────────────

export interface Env {
  AI: Ai;
}

// ── Validation ────────────────────────────────────────────────────────────────

export interface ValidationError {
  field: string;
  message: string;
}
