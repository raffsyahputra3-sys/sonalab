// Pemeriksaan impor: semua modul (kecuali ui/app.js yang butuh DOM saat impor)
// harus bisa diimpor tanpa galat di Node.
const modul = [
  '../src/audio/fft.js',
  '../src/audio/peaks.js',
  '../src/audio/mic.js',
  '../src/audio/tone.js',
  '../src/analysis/regression.js',
  '../src/analysis/uncertainty.js',
  '../src/analysis/physics.js',
  '../src/storage/db.js',
  '../src/ai/client.js',
  '../src/ai/prompts.js',
  '../src/ai/guardrails.js',
  '../src/export/file.js',
  '../src/export/csv.js',
  '../src/export/png.js',
  '../src/export/summary.js',
  '../src/guide/guide.js',
  '../src/content/konsep.js',
  '../src/ui/state.js',
  '../src/ui/komponen.js',
  '../src/ui/spektrum.js',
  '../src/ui/grafik.js',
  '../src/ui/screens/siapkan.js',
  '../src/ui/screens/prediksi.js',
  '../src/ui/screens/ukur.js',
  '../src/ui/screens/jelaskan.js',
  '../src/ui/screens/hasil.js',
  '../src/ui/screens/konsep.js',
];

for (const m of modul) {
  await import(m);
  console.log('ok  ' + m);
}
console.log(`\n${modul.length} modul diimpor tanpa galat.`);
