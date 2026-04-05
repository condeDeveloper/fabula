import type { StoryRequest, ValidationError } from "./types";

const MIN_AGE = 2;
const MAX_AGE = 8;
const MAX_NAME_LENGTH = 50;
const MAX_THEME_LENGTH = 100;

export interface ValidationResult {
  ok: true;
  data: StoryRequest;
}

export interface ValidationFailure {
  ok: false;
  errors: ValidationError[];
}

export function validateRequest(
  body: unknown
): ValidationResult | ValidationFailure {
  const errors: ValidationError[] = [];

  if (typeof body !== "object" || body === null || Array.isArray(body)) {
    return { ok: false, errors: [{ field: "body", message: "Request body must be a JSON object" }] };
  }

  const raw = body as Record<string, unknown>;

  // childName
  if (typeof raw.childName !== "string" || raw.childName.trim().length === 0) {
    errors.push({ field: "childName", message: "childName must be a non-empty string" });
  } else if (raw.childName.trim().length > MAX_NAME_LENGTH) {
    errors.push({ field: "childName", message: `childName must be at most ${MAX_NAME_LENGTH} characters` });
  }

  // age
  if (typeof raw.age !== "number" || !Number.isInteger(raw.age)) {
    errors.push({ field: "age", message: "age must be an integer" });
  } else if (raw.age < MIN_AGE || raw.age > MAX_AGE) {
    errors.push({ field: "age", message: `age must be between ${MIN_AGE} and ${MAX_AGE}` });
  }

  // theme
  if (typeof raw.theme !== "string" || raw.theme.trim().length === 0) {
    errors.push({ field: "theme", message: "theme must be a non-empty string" });
  } else if (raw.theme.trim().length > MAX_THEME_LENGTH) {
    errors.push({ field: "theme", message: `theme must be at most ${MAX_THEME_LENGTH} characters` });
  }

  if (errors.length > 0) {
    return { ok: false, errors };
  }

  return {
    ok: true,
    data: {
      childName: (raw.childName as string).trim(),
      age: raw.age as number,
      theme: (raw.theme as string).trim(),
    },
  };
}
