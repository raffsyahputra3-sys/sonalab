// src/ui/screens/ukur.js
// Layar Ukur: spektrum live, pembangkit nada, pencatatan puncak, tabel + grafik.

import { esc, angka, subtab } from '../komponen.js';
import { gambarSpektrum, gambarBatangLevel } from '../spektrum.js';
import { gambarGrafik } from '../grafik.js';
import { openMic, closeMic, isOpen, bacaSampel, sampleRate, level, audioContext, mulaiRekam, hentiRekam } from '../../audio/mic.js';
import { analisisSpektrum } from '../../audio/peaks.js';
import { playTone, stopTone, tuneTone, isTonePlaying, setContext, playBuffer, PERINGATAN_DENGAR } from '../../audio/tone.js';
import { buatChirp, ukurSelang } from '../../audio/ranging.js';
import { xUntukN } from '../../analysis/physics.js';
import { state, pesan } from '../state.js';

let tabAktif = 'rekam';
let analisisTerakhir = null;
let intervalHandle = null;
let rafHandle = null;

function duaHp() {
  return state.metode !== 'tabung';
}

function titikData() {
  if (duaHp()) {
    return state.jarak
      .filter((k) => k.dipakai)
      .map((k) => ({ x: Number(k.d_m) || 0, y: Number(k.dt_ms) || 0, label: '' }));
  }
  return state.puncak
    .filter((k) => k.dipakai)
    .map((k) => ({
      x: xUntukN(state.mode, Number(k.n) || 0),
      y: Number(k.f_hz) || 0,
      yerr: Number(k.ralat_hz) || 0,
      label: 'n' + k.n,
    }));
}

function labelX() {
  if (duaHp()) return 'jarak D (m)';
  return state.mode === 'terbuka' ? 'n' : '2n - 1';
}

function garisAcuan() {
  return state.tampilGarisAcuan && state.acuan ? { a: state.acuan.a, b: state.acuan.b } : null;
}

const IKON_MIC =
  '<svg viewBox="0 0 24 24" width="30" height="30" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="9" y="2" width="6" height="11" rx="3"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3M9 21h6"/></svg>';
const IKON_STOP =
  '<svg viewBox="0 0 24 24" width="28" height="28" fill="currentColor" aria-hidden="true"><rect x="6" y="6" width="12" height="12" rx="2.5"/></svg>';
const IKON_TARGET =
  '<svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" aria-hidden="true"><circle cx="12" cy="12" r="8"/><circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3"/></svg>';
const IKON_DAFTAR =
  '<svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" aria-hidden="true"><path d="M8 6h12M8 12h12M8 18h12M3.5 6h.01M3.5 12h.01M3.5 18h.01"/></svg>';

// ---------- Metode dua HP ----------
const JEDA_PEMANCAR_S = { 1: 1.5, 2: 4.5 }; // HP 1 memancar lebih dulu, HP 2 menyusul
const DURASI_REKAM_S = 7;
const HITUNG_MUNDUR_S = 3;
let sesi = null;

function setStatus(teks) {
  const el = typeof document !== 'undefined' ? document.getElementById('status-ukur') : null;
  if (el) el.textContent = teks;
}

function batalSesi() {
  if (!sesi) return;
  sesi.timers.forEach((t) => clearTimeout(t));
  sesi.timers = [];
  try {
    hentiRekam();
  } catch {
    /* abaikan */
  }
  closeMic();
  sesi = null;
}

function fmtSigned(x) {
  const v = Number(x);
  return Number.isFinite(v) ? (v >= 0 ? '+' : '') + v.toFixed(3) : '-';
}

function htmlDuaHp() {
  const p = Number(state.peran) === 2 ? 2 : 1;
  const ada = state.iSayaMs !== '' && Number.isFinite(Number(state.iSayaMs));
  const dtGabung = ada && state.mitraMs !== '' ? Number(state.iSayaMs) + Number(state.mitraMs) : NaN;
  const vKasar = Number.isFinite(dtGabung) && dtGabung > 0 && Number(state.jarakSekarang) > 0
    ? (2 * Number(state.jarakSekarang)) / (dtGabung / 1000)
    : NaN;
  return `
  <section class="kartu">
    <h3>Peran HP ini</h3>
    <div class="peran">
      <button class="peran-btn${p === 1 ? ' terpilih' : ''}" data-action="pilih-peran" data-peran="1" aria-pressed="${p === 1}">HP 1<br><small>memancar lebih dulu</small></button>
      <button class="peran-btn${p === 2 ? ' terpilih' : ''}" data-action="pilih-peran" data-peran="2" aria-pressed="${p === 2}">HP 2<br><small>menyusul</small></button>
    </div>
    <p class="muted kecil" style="margin-top:10px">Dua HP harus memilih peran yang berbeda.</p>
  </section>

  <section class="kartu">
    <h3>Ukur satu jarak</h3>
    <ol class="langkah-ol">
      <li>Hadapkan speaker dan mic kedua HP satu sama lain, tinggi sama.</li>
      <li>Ukur jarak D, isi di bawah.</li>
      <li>Hitung bersama "3, 2, 1" lalu tekan <b>Mulai</b> di kedua HP. Diam selama ${DURASI_REKAM_S} detik.</li>
    </ol>
    <label class="baris"><span>Jarak antar-HP D (m)</span>
      <input type="number" step="0.001" min="0" data-bind="jarakSekarang" data-num="1" value="${esc(state.jarakSekarang)}">
    </label>
    <div id="status-ukur" class="status-ukur" role="status">${sesi ? 'Sedang berjalan...' : 'Siap. Tekan Mulai.'}</div>
    <div class="baris-tombol">
      <button class="utama" data-action="mulai-duahp">Mulai</button>
      <button data-action="batal-duahp">Batal</button>
    </div>
    ${ada ? `<div class="hasil-besar">Selang HP ini: ${fmtSigned(state.iSayaMs)} ms</div>
    <p class="muted kecil">Tulis angka ini lengkap dengan tanda + atau − di HP lain, dan sebaliknya.</p>` : ''}
    <p class="muted kecil" style="margin-top:10px">${esc(PERINGATAN_DENGAR)}</p>
  </section>

  <section class="kartu">
    <h3>Gabungkan kedua HP</h3>
    <label class="baris"><span>Selang HP lain (ms, dengan tanda)</span>
      <input type="number" step="0.001" data-bind="mitraMs" data-num="1" data-rerender="1" value="${esc(state.mitraMs)}">
    </label>
    <div class="baca" style="margin-top:8px">
      <span class="chip">dt = ${Number.isFinite(dtGabung) ? angka(dtGabung, 3) + ' ms' : '-'}</span>
      <span class="chip">v kasar = ${Number.isFinite(vKasar) ? angka(vKasar, 1) + ' m/s' : '-'}</span>
    </div>
    <div class="baris-tombol">
      <button class="utama" data-action="catat-duahp"${Number.isFinite(dtGabung) && Number(state.jarakSekarang) > 0 ? '' : ' disabled'}>Catat data</button>
    </div>
  </section>`;
}

function htmlRekam() {
  if (duaHp()) return htmlDuaHp();
  const puncakLive = analisisTerakhir?.peaks || [];
  const buka = isOpen();
  return `
  <section class="kartu">
    <h3>Spektrum langsung</h3>
    <canvas id="spektrum" class="kanvas-spektrum"></canvas>
    <canvas id="level" class="kanvas-level"></canvas>
    <div class="pemutar">
      <button class="bulat" data-action="catat-puncak" aria-label="Catat puncak terkuat"${buka ? '' : ' disabled'}>${IKON_TARGET}</button>
      <button class="bulat besar${buka ? ' aktif' : ''}" data-action="${buka ? 'tutup-mic' : 'buka-mic'}" aria-label="${buka ? 'Matikan mic' : 'Nyalakan mic'}">${buka ? IKON_STOP : IKON_MIC}</button>
      <button class="bulat" data-action="catat-semua" aria-label="Catat semua puncak"${buka ? '' : ' disabled'}>${IKON_DAFTAR}</button>
    </div>
    <div class="pemutar-label"><span>Terkuat</span><span>${buka ? 'Matikan' : 'Mic'}</span><span>Semua</span></div>
    <p class="muted kecil" style="margin-top:12px">${esc(PERINGATAN_DENGAR)}</p>
  </section>

  <section class="kartu">
    <h3>Puncak terdeteksi</h3>
    <div id="baca-puncak" class="baca">
      ${puncakLive.length ? puncakLive.map((p) => `<span class="chip">${angka(p.f_hz, 1)} Hz ± ${angka(p.ralat_hz, 2)}</span>`).join('') : '<span class="muted">Belum ada puncak terdeteksi.</span>'}
    </div>
  </section>

  <section class="kartu">
    <h3>Nada referensi</h3>
    <label class="baris"><span>Frekuensi</span>
      <span><input id="nada-freq" type="number" min="100" max="2000" step="1" data-bind="nadaFreq" data-num="1" value="${esc(state.nadaFreq)}"> Hz</span>
    </label>
    <input id="nada-slider" type="range" min="100" max="2000" step="1" value="${esc(state.nadaFreq)}">
    <div class="baris-tombol">
      <button data-action="toggle-nada">${isTonePlaying() ? 'Stop nada' : 'Putar nada'}</button>
      <span class="muted kecil">Geser perlahan; berhenti saat puncak spektrum paling tinggi dan stabil.</span>
    </div>
  </section>`;
}

function htmlDataDuaHp() {
  const baris = state.jarak
    .map((k, i) => {
      const v = Number(k.dt_ms) > 0 ? (2 * Number(k.d_m)) / (Number(k.dt_ms) / 1000) : NaN;
      return `
      <div class="item">
        <div class="item-info">
          <label class="baris"><span>D (m)</span><input type="number" step="0.001" min="0" data-bind="jarak.${i}.d_m" data-num="1" data-rerender="1" value="${esc(k.d_m)}"></label>
          <label class="baris"><span>dt (ms)</span><input type="number" step="0.001" data-bind="jarak.${i}.dt_ms" data-num="1" data-rerender="1" value="${esc(k.dt_ms)}"></label>
          <small>v kasar = ${angka(v, 1)} m/s</small>
        </div>
        <label class="pakai"><input type="checkbox" data-bind="jarak.${i}.dipakai" data-check="1" data-rerender="1"${k.dipakai ? ' checked' : ''}>dipakai</label>
        <button class="kecil bahaya" data-action="hapus-jarak" data-i="${i}" aria-label="Hapus">×</button>
      </div>`;
    })
    .join('');
  return `
  <section class="kartu">
    <h3>Tabel data</h3>
    ${state.jarak.length ? `<div class="daftar">${baris}</div>` : '<p class="muted">Belum ada data. Ukur satu jarak di tab Ukur lalu tekan Catat data.</p>'}
    <div class="baris-tombol">
      <button data-action="kosongkan-jarak"${state.jarak.length ? '' : ' disabled'}>Kosongkan tabel</button>
    </div>
  </section>`;
}

function htmlData() {
  if (duaHp()) return htmlDataDuaHp();
  const baris = state.puncak
    .map((k, i) => {
      const x = xUntukN(state.mode, Number(k.n) || 0);
      return `
      <div class="item">
        <input class="mini" type="number" min="1" step="1" aria-label="n" data-bind="puncak.${i}.n" data-num="1" data-rerender="1" value="${esc(k.n)}">
        <div class="item-info"><b>${angka(k.f_hz, 2)} Hz</b><small>± ${angka(k.ralat_hz, 3)} Hz · x = ${angka(x, 0)}</small></div>
        <label class="pakai"><input type="checkbox" data-bind="puncak.${i}.dipakai" data-check="1" data-rerender="1"${k.dipakai ? ' checked' : ''}>dipakai</label>
        <button class="kecil bahaya" data-action="hapus-puncak" data-i="${i}" aria-label="Hapus">×</button>
      </div>`;
    })
    .join('');
  return `
  <section class="kartu">
    <h3>Tabel data</h3>
    ${state.puncak.length ? `<div class="daftar">${baris}</div>` : '<p class="muted">Belum ada data. Buka tab Rekam, nyalakan mic, lalu catat puncak.</p>'}
    <div class="baris-tombol">
      <button data-action="kosongkan"${state.puncak.length ? '' : ' disabled'}>Kosongkan tabel</button>
    </div>
  </section>`;
}

function htmlGrafik() {
  return `
  <section class="kartu">
    <h3>Grafik f terhadap x</h3>
    <canvas id="grafik" class="kanvas-grafik"></canvas>
    <p class="muted kecil" style="margin-top:8px">${duaHp() ? 'Sumbu tegak: dt = jumlah dua selang waktu (ms). Titik harus membentuk garis lurus.' : `x = ${labelX()} untuk tabung ${state.mode === 'terbuka' ? 'dua ujung terbuka' : 'satu ujung tertutup'}.`}</p>
    <div class="baris-tombol">
      <button data-action="toggle-garis"${state.acuan ? '' : ' disabled'}>${state.tampilGarisAcuan ? 'Sembunyikan garis acuan' : 'Tampilkan garis acuan'}</button>
    </div>
  </section>`;
}

export function render() {
  const tabs = subtab(
    [
      ['rekam', duaHp() ? 'Ukur' : 'Rekam'],
      ['data', `Data (${duaHp() ? state.jarak.length : state.puncak.length})`],
      ['grafik', 'Grafik'],
    ],
    tabAktif,
    'tab-ukur'
  );
  const isi = tabAktif === 'data' ? htmlData() : tabAktif === 'grafik' ? htmlGrafik() : htmlRekam();
  const html = `${tabs}${isi}`;

  const nav = `
    <button class="pindah-btn" data-action="ke-prediksi">← Prediksi</button>
    <button class="pindah-btn utama" data-action="ke-jelaskan">Lanjut → Jelaskan</button>`;

  return { html, mount, nav };
}

function mount(root) {
  const kanvasSpektrum = root.querySelector('#spektrum');
  const kanvasLevel = root.querySelector('#level');
  const kanvasGrafik = root.querySelector('#grafik');
  const baca = root.querySelector('#baca-puncak');
  const slider = root.querySelector('#nada-slider');
  const freq = root.querySelector('#nada-freq');

  if (kanvasGrafik) gambarGrafik(kanvasGrafik, titikData(), { labelX: labelX(), labelY: duaHp() ? 'dt (ms)' : 'f (Hz)', garis: garisAcuan() });

  if (slider && freq) {
    slider.addEventListener('input', () => {
      freq.value = slider.value;
      if (isTonePlaying()) tuneTone(Number(slider.value));
    });
    freq.addEventListener('input', () => {
      slider.value = freq.value;
      if (isTonePlaying()) tuneTone(Number(freq.value));
    });
  }

  if (!kanvasSpektrum) {
    return () => {
      stopLoop();
      if (sesi && !sesi.berjalan) batalSesi();
    };
  }

  if (!isOpen()) {
    gambarSpektrum(kanvasSpektrum, null, 0, []);
    gambarBatangLevel(kanvasLevel, 0);
    return () => stopLoop();
  }

  gambarBatangLevel(kanvasLevel, level());
  mulaiLoop(kanvasSpektrum, baca, kanvasLevel);
  return () => stopLoop();
}

function mulaiLoop(kanvas, bacaEl, kanvasLevel) {
  stopLoop();
  let terakhir = 0;
  intervalHandle = setInterval(() => {
    if (!isOpen()) return;
    const now = performance.now();
    if (now - terakhir < 120) return;
    terakhir = now;
    try {
      analisisTerakhir = analisisSpektrum(bacaSampel(), sampleRate(), { maxPeaks: 6, minHz: 80, maxHz: 4000 });
      gambarBatangLevel(kanvasLevel, level());
      if (bacaEl && analisisTerakhir.peaks.length) {
        bacaEl.innerHTML = analisisTerakhir.peaks
          .map((p) => `<span class="chip">${angka(p.f_hz, 1)} Hz ± ${angka(p.ralat_hz, 2)}</span>`)
          .join('');
      }
    } catch {
      /* lewati frame */
    }
  }, 60);

  const gambar = () => {
    if (!isOpen()) {
      rafHandle = null;
      return;
    }
    if (analisisTerakhir) {
      gambarSpektrum(kanvas, analisisTerakhir.mag, analisisTerakhir.binHz, analisisTerakhir.peaks, { fMax: 4000 });
    }
    rafHandle = requestAnimationFrame(gambar);
  };
  rafHandle = requestAnimationFrame(gambar);
}

function stopLoop() {
  if (intervalHandle) clearInterval(intervalHandle);
  if (rafHandle) cancelAnimationFrame(rafHandle);
  intervalHandle = null;
  rafHandle = null;
}

function rapikanNomor() {
  state.puncak.sort((a, b) => (Number(a.f_hz) || 0) - (Number(b.f_hz) || 0));
  state.puncak.forEach((k, i) => {
    k.n = i + 1;
  });
}

function tambahPuncak(peaks) {
  for (const p of peaks) {
    state.puncak.push({
      n: state.puncak.length + 1,
      f_hz: Math.round(p.f_hz * 100) / 100,
      ralat_hz: Math.round(p.ralat_hz * 1000) / 1000,
      dipakai: true,
    });
  }
  rapikanNomor();
  pesan(`${peaks.length} puncak dicatat.`, 'sukses');
}

export const aksi = {
  'pilih-peran': (btn, e, api) => {
    state.peran = Number(btn.dataset.peran) === 2 ? 2 : 1;
    api.render();
  },
  'mulai-duahp': async (btn, e, api) => {
    if (sesi) return;
    if (!(Number(state.jarakSekarang) > 0)) {
      pesan('Isi jarak D (m) dulu.', 'galat');
      api.render();
      return;
    }
    try {
      await openMic({ fftSize: 2048 });
    } catch (err) {
      pesan('Gagal menyalakan mic: ' + err.message + ' (butuh HTTPS/localhost dan izin mic).', 'galat');
      api.render();
      return;
    }
    setContext(audioContext());
    const sr = sampleRate();
    const peran = Number(state.peran) === 2 ? 2 : 1;
    sesi = { timers: [], berjalan: false };
    state.iSayaMs = '';
    const s0 = sesi;
    const lagi = (ms, fn) => s0.timers.push(setTimeout(fn, ms));

    for (let i = 0; i < HITUNG_MUNDUR_S; i++) lagi(i * 1000, () => setStatus(`Bersiap... ${HITUNG_MUNDUR_S - i}`));
    lagi(HITUNG_MUNDUR_S * 1000, () => {
      s0.berjalan = true;
      try {
        mulaiRekam();
      } catch (err) {
        batalSesi();
        pesan('Gagal merekam: ' + err.message, 'galat');
        api.render();
        return;
      }
      const t0 = performance.now();
      const tik = setInterval(() => {
        const sisa = Math.max(0, DURASI_REKAM_S - (performance.now() - t0) / 1000);
        setStatus(`Merekam... ${sisa.toFixed(0)} dtk (HP ${peran})`);
      }, 250);
      s0.timers.push(tik);
      lagi(JEDA_PEMANCAR_S[peran] * 1000, () => playBuffer(buatChirp(sr), sr));
      lagi(DURASI_REKAM_S * 1000, () => {
        clearInterval(tik);
        const rek = hentiRekam();
        closeMic();
        sesi = null;
        const r = ukurSelang(rek, sr);
        if (!r.ok) {
          pesan(r.alasan, 'galat');
        } else if ((peran === 1 && r.selangMs <= 0) || (peran === 2 && r.selangMs >= 0)) {
          pesan('Urutan chirp tidak sesuai peran. Pastikan HP 1 dan HP 2 memilih peran berbeda dan menekan Mulai bersamaan.', 'galat');
        } else {
          state.iSayaMs = Math.round(r.selangMs * 1000) / 1000;
          pesan('Selesai. Tulis angka selang ini di HP lain.', 'sukses');
        }
        api.render();
      });
    });
    api.render();
  },
  'batal-duahp': (btn, e, api) => {
    batalSesi();
    pesan('Pengukuran dibatalkan.', 'info');
    api.render();
  },
  'catat-duahp': (btn, e, api) => {
    const dt = Number(state.iSayaMs) + Number(state.mitraMs);
    const d = Number(state.jarakSekarang);
    if (!(d > 0) || !Number.isFinite(dt) || dt <= 0) {
      pesan('Data belum lengkap atau dt tidak masuk akal. Periksa tanda + / − angka kedua HP.', 'galat');
      api.render();
      return;
    }
    state.jarak.push({ d_m: d, dt_ms: Math.round(dt * 1000) / 1000, dipakai: true });
    state.iSayaMs = '';
    state.mitraMs = '';
    state.jarakSekarang = '';
    pesan('Data dicatat. Ubah jarak lalu ulangi.', 'sukses');
    api.render();
  },
  'hapus-jarak': (btn, e, api) => {
    state.jarak.splice(Number(btn.dataset.i), 1);
    api.render();
  },
  'kosongkan-jarak': (btn, e, api) => {
    state.jarak = [];
    api.render();
  },
  'tab-ukur': (btn, e, api) => {
    tabAktif = ['rekam', 'data', 'grafik'].includes(btn.dataset.tab) ? btn.dataset.tab : 'rekam';
    api.render();
  },
  'buka-mic': async (btn, e, api) => {
    try {
      await openMic({ fftSize: 16384 });
      setContext(audioContext());
      pesan('Mic aktif. Constraint AGC/NS/EC dimatikan.', 'sukses');
    } catch (err) {
      pesan('Gagal menyalakan mic: ' + err.message + ' (butuh HTTPS/localhost dan izin mic).', 'galat');
    }
    api.render();
  },
  'tutup-mic': (btn, e, api) => {
    if (isTonePlaying()) stopTone();
    closeMic();
    state.nadaAktif = false;
    pesan('Mic dimatikan.', 'info');
    api.render();
  },
  'toggle-nada': (btn, e, api) => {
    if (isTonePlaying()) {
      stopTone();
      state.nadaAktif = false;
    } else {
      setContext(audioContext());
      playTone(Number(state.nadaFreq) || 440, { volume: 0.08 });
      state.nadaAktif = true;
    }
    api.render();
  },
  'catat-puncak': (btn, e, api) => {
    const peaks = analisisTerakhir?.peaks || [];
    if (!peaks.length) {
      pesan('Belum ada puncak yang terdeteksi. Pastikan nada terdengar jelas.', 'info');
      api.render();
      return;
    }
    const kuat = peaks.reduce((a, b) => (b.mag > a.mag ? b : a));
    tambahPuncak([kuat]);
    api.render();
  },
  'catat-semua': (btn, e, api) => {
    const peaks = analisisTerakhir?.peaks || [];
    if (!peaks.length) {
      pesan('Belum ada puncak yang terdeteksi.', 'info');
      api.render();
      return;
    }
    tambahPuncak(peaks);
    api.render();
  },
  'hapus-puncak': (btn, e, api) => {
    state.puncak.splice(Number(btn.dataset.i), 1);
    state.puncak.forEach((k, i) => {
      k.n = i + 1;
    });
    api.render();
  },
  kosongkan: (btn, e, api) => {
    state.puncak = [];
    api.render();
  },
  'toggle-garis': (btn, e, api) => {
    state.tampilGarisAcuan = !state.tampilGarisAcuan;
    api.render();
  },
  'ke-prediksi': (btn, e, api) => {
    state.langkah = 'prediksi';
    api.render();
  },
  'ke-jelaskan': (btn, e, api) => {
    state.langkah = 'jelaskan';
    api.render();
  },
};
