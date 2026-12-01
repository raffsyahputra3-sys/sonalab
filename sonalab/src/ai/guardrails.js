// src/ai/guardrails.js
// Pengaman AI + fallback rule-based agar alur tetap lengkap tanpa AI.

const KATA_BOCOR = [
  /\b\d{3}[.,]\d\s*m\/s\b/i,
  /\bnilai acuan\b/i,
  /\bgradien yang benar\b/i,
];

/** Buang kalimat yang membocorkan hasil. */
export function saringBocoran(teks) {
  if (!teks) return '';
  const kalimat = String(teks).split(/(?<=[.!?])\s+/);
  const aman = kalimat.filter((k) => !KATA_BOCOR.some((re) => re.test(k)));
  const hasil = aman.join(' ').trim();
  return hasil || 'Umpan balik tidak dapat ditampilkan. Coba periksa penjelasanmu bersama guru.';
}

/** Label sumber umpan balik - transparansi penggunaan AI (ROADMAP-MVP §8). */
export const LABEL = {
  ai: 'Umpan balik AI (otomatis, bisa salah - periksa dengan guru)',
  aturan: 'Umpan balik otomatis (tanpa AI)',
};

/**
 * Umpan balik rule-based sederhana: periksa kelengkapan dan kata kunci penalaran.
 */
export function fallbackRuleBased({ prediksi, penjelasan }) {
  const p = (prediksi || '').toLowerCase();
  const j = (penjelasan || '').toLowerCase();
  const catatan = [];

  if (p.trim().length < 15) {
    catatan.push('Prediksimu masih sangat singkat. Sebutkan besaran yang akan berubah, misalnya frekuensi atau panjang gelombang.');
  } else {
    catatan.push('Prediksimu sudah cukup jelas. Lanjutkan dengan penjelasan yang menghubungkan panjang tabung dan panjang gelombang.');
  }

  const adaKataKunci = ['frekuensi', 'panjang gelombang', 'resonansi', 'panjang tabung', 'gelombang'].filter((k) =>
    j.includes(k)
  );
  if (adaKataKunci.length === 0) {
    catatan.push('Penjelasanmu belum memakai istilah kunci (frekuensi, panjang gelombang, resonansi). Coba hubungkan ketiganya.');
  } else {
    catatan.push(`Kamu sudah menyebut: ${adaKataKunci.join(', ')}. Pastikan hubungan sebab-akibatnya kamu tulis, bukan hanya istilahnya.`);
  }

  if (!j.includes('karena') && !j.includes('sehingga')) {
    catatan.push('Tambahkan kata penghubung sebab-akibat (karena, sehingga) agar alasanmu terlihat jelas.');
  }

  catatan.push('Petunjuk berikutnya: bandingkan v hasil hitunganmu dengan v teori pada suhu ruang, lalu sebutkan sumber ralat utamanya.');

  return {
    sumber: 'aturan',
    label: LABEL.aturan,
    teks: catatan.join(' '),
  };
}
