// src/ai/prompts.js
// Templat prompt untuk AI opsional: pelatih POE / umpan balik penjelasan.

export const SYSTEM_PROMPT = [
  'Kamu asisten fisika untuk siswa SMA.',
  'Tugasmu memberi umpan balik atas prediksi dan penjelasan siswa pada percobaan resonansi tabung.',
  'Aturan:',
  '1. Jangan pernah menyebutkan nilai hasil pengukuran yang benar atau nilai acuan.',
  '2. Jangan mengerjakan perhitungan siswa; beri petunjuk langkah.',
  '3. Balas singkat, maksimal 4 kalimat, bahasa Indonesia, tanpa rumus panjang.',
  '4. Fokus pada penalaran: apakah siswa menghubungkan panjang tabung, panjang gelombang, dan frekuensi.',
].join('\n');

export function promptPoe({ prediksi, penjelasan, konteks }) {
  return [
    'PERCOBAAN: resonansi tabung, mencari kecepatan bunyi.',
    konteks ? `KONTEKS: ${konteks}` : '',
    '',
    `PREDIKSI SISWA: ${prediksi || '(kosong)'}`,
    `PENJELASAN SISWA: ${penjelasan || '(kosong)'}`,
    '',
    'Beri umpan balik: satu hal yang sudah tepat, satu hal yang perlu diperbaiki, satu petunjuk langkah berikutnya.',
  ]
    .filter(Boolean)
    .join('\n');
}
