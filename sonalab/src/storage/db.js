// src/storage/db.js
// IndexedDB + fallback localStorage (ROADMAP-MVP §2). Offline.

const DB_NAME = 'sonalab';
const DB_VERSION = 1;
const STORE = 'percobaan';
const LS_KEY = 'sonalab:percobaan';

export function idBaru() {
  return 'p_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
}

function punyaIDB() {
  try {
    return typeof indexedDB !== 'undefined' && indexedDB !== null;
  } catch {
    return false;
  }
}

function bukaDb() {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE)) {
        db.createObjectStore(STORE, { keyPath: 'id' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

async function denganStore(mode, aksi) {
  const db = await bukaDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, mode);
    const store = tx.objectStore(STORE);
    let hasil;
    const req = aksi(store);
    if (req) {
      req.onsuccess = () => {
        hasil = req.result;
      };
    }
    tx.oncomplete = () => {
      db.close();
      resolve(hasil);
    };
    tx.onerror = () => {
      db.close();
      reject(tx.error);
    };
  });
}

// ---- fallback localStorage ----
function lsSemua() {
  try {
    return JSON.parse(localStorage.getItem(LS_KEY) || '{}');
  } catch {
    return {};
  }
}
function lsTulis(obj) {
  localStorage.setItem(LS_KEY, JSON.stringify(obj));
}

export async function simpanPercobaan(data) {
  const rec = {
    ...data,
    id: data.id || idBaru(),
    diperbarui: new Date().toISOString(),
  };
  if (!punyaIDB()) {
    const semua = lsSemua();
    semua[rec.id] = rec;
    lsTulis(semua);
    return rec;
  }
  await denganStore('readwrite', (s) => s.put(rec));
  return rec;
}

export async function muatPercobaan(id) {
  if (!punyaIDB()) return lsSemua()[id] || null;
  return (await denganStore('readonly', (s) => s.get(id))) || null;
}

export async function daftarPercobaan() {
  if (!punyaIDB()) return Object.values(lsSemua());
  const semua = await denganStore('readonly', (s) => s.getAll());
  return (semua || []).sort((a, b) => (b.diperbarui || '').localeCompare(a.diperbarui || ''));
}

export async function hapusPercobaan(id) {
  if (!punyaIDB()) {
    const semua = lsSemua();
    delete semua[id];
    lsTulis(semua);
    return;
  }
  await denganStore('readwrite', (s) => s.delete(id));
}

/** Ekspor seluruh isi DB (dipakai ekspor/backup). */
export async function eksporSemua() {
  return daftarPercobaan();
}
