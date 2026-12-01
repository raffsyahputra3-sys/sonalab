// src/export/file.js
// Helper unduh berkas (dipakai csv.js dan png.js).

export function unduhBlob(blob, namaFile) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = namaFile;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

export function unduhTeks(teks, namaFile, tipe = 'text/plain;charset=utf-8') {
  unduhBlob(new Blob([teks], { type: tipe }), namaFile);
}

export function namaBerkas(percobaan, ekstensi) {
  const dasar = (percobaan?.siswa || 'siswa').replace(/[^\w\-]+/g, '_').slice(0, 24);
  const tgl = new Date().toISOString().slice(0, 10);
  return `sonalab_${dasar}_${tgl}.${ekstensi}`;
}
