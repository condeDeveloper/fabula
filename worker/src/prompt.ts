import type { StoryRequest } from "./types";

// ── Age-adaptive length hint ──────────────────────────────────────────────────

function storyLengthHint(age: number): string {
  if (age <= 3) return "60 a 80 palavras (bem curtinha, frases simples de até 8 palavras)";
  if (age <= 5) return "80 a 120 palavras (curta, frases simples)";
  return "120 a 180 palavras (pode ter um pequeno probleminha e uma solução gentil)";
}

function vocabularyHint(age: number): string {
  if (age <= 3) return "Use apenas palavras do cotidiano de bebês e crianças bem pequenas.";
  if (age <= 5) return "Use vocabulário simples; as 'palavras mágicas' podem ser um pouco mais elaboradas, com definições bem fáceis.";
  return "Pode usar palavras levemente poéticas ou incomuns como palavras mágicas, sempre com definições acessíveis.";
}

// ── Prompts ───────────────────────────────────────────────────────────────────

/**
 * System prompt sets the model's persona and hard constraints.
 * Kept concise to leave token budget for the story itself.
 */
export function buildSystemPrompt(): string {
  return `Você é um contador de histórias gentil e imaginativo para crianças pequenas de 2 a 8 anos.
Todas as suas histórias são escritas em Português do Brasil.

REGRAS INVIOLÁVEIS:
- Nenhuma violência, luta, sangue ou ferimento
- Nenhuma morte, perda ou luto
- Nenhum monstro assustador, pesadelo ou cena de terror
- Nenhuma arma de qualquer tipo
- Nenhum conflito explícito ou discussão entre personagens
- Nenhum tema adulto (romance, medo existencial, doenças graves)
- Toda história deve ter um tom acolhedor, encorajador e tranquilizante

Você SEMPRE responde com um objeto JSON válido — sem markdown, sem blocos de código, sem comentários, sem texto fora do JSON.
A primeira coisa que você escreve é { e a última é }.`;
}

/**
 * User prompt drives the specific story request.
 * Includes a concrete output example so the model has an unambiguous template.
 */
export function buildUserPrompt(req: StoryRequest): string {
  const lengthHint = storyLengthHint(req.age);
  const vocabHint = vocabularyHint(req.age);

  return `Escreva uma história de ninar em Português do Brasil para uma criança chamada ${req.childName}, que tem ${req.age} anos.
Tema da história: ${req.theme}

REQUISITOS:
- Comprimento: ${lengthHint}
- ${vocabHint}
- Use contexto cultural brasileiro quando for natural (natureza brasileira, brincadeiras, comidas, festas, animais do Brasil, etc.)
- A história deve terminar com a criança tranquila, feliz ou prestes a dormir
- As 3 "palavras mágicas" devem aparecer na história e ter definições que qualquer criança de ${req.age} anos entenda
- As definições das palavras mágicas devem ser em Português do Brasil

FORMATO DE SAÍDA — responda com EXATAMENTE este JSON e nada mais:
{
  "title": "Título da história aqui",
  "story": "Texto completo da história aqui.",
  "magicWords": [
    { "word": "palavra1", "meaning": "definição bem simples para criança de ${req.age} anos" },
    { "word": "palavra2", "meaning": "definição bem simples para criança de ${req.age} anos" },
    { "word": "palavra3", "meaning": "definição bem simples para criança de ${req.age} anos" }
  ]
}

IMPORTANTE: magicWords deve ter EXATAMENTE 3 itens. Não escreva nada antes ou depois do objeto JSON.`;
}
