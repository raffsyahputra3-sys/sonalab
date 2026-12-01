// src/ai/client.js
// Klien AI lewat fungsi serverless (perantara API LLM, model-agnostik).
// AI OPSIONAL: bila endpoint kosong/gagal -> fallback rule-based.

import { SYSTEM_PROMPT, promptPoe } from './prompts.js';
import { fallbackRuleBased, saringBocoran, LABEL } from './guardrails.js';

export const AI_CONFIG = {
  // Isi dengan URL fungsi serverless-mu, mis. '/api/umpan-balik'.
  // Kosong = AI nonaktif.
  endpoint: '',
  model: 'model-agnostik',
};

export function aiSiap() {
  return aiAktif() && !!AI_CONFIG.endpoint;
}

let aktif = false;
export function aiAktif() {
  return aktif;
}
export function setAiAktif(v) {
  aktif = !!v;
}

/**
 * Minta umpan balik. Selalu mengembalikan hasil (AI atau rule-based).
 * @param {{ prediksi:string, penjelasan:string, konteks?:string, signal?:AbortSignal }} input
 */
export async function mintaUmpanBalik(input) {
  if (!aiSiap()) {
    return fallbackRuleBased(input);
  }
  try {
    const res = await fetch(AI_CONFIG.endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        model: AI_CONFIG.model,
        system: SYSTEM_PROMPT,
        prompt: promptPoe(input),
      }),
      signal: input.signal,
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    const teks = data.teks || data.text || data.output || '';
    const bersih = saringBocoran(teks);
    if (!bersih) throw new Error('kosong');
    return { sumber: 'ai', label: LABEL.ai, teks: bersih };
  } catch {
    return fallbackRuleBased(input);
  }
}
