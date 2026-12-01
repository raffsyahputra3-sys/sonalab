// src/audio/mic.js
// Izin mic + getUserMedia. Constraint AGC/NS/EC = false (ROADMAP-MVP §2).
// Hasil tergantung browser/perangkat — wajib diuji di beberapa HP.

let stream = null;
let ctx = null;
let analyser = null;
let source = null;
let buf = null;

/**
 * @param {{ fftSize?: number }} [opts]
 * @returns {Promise<{ sampleRate: number, fftSize: number }>}
 */
export async function openMic(opts = {}) {
  const fftSize = opts.fftSize ?? 16384;
  if (!navigator.mediaDevices?.getUserMedia) {
    throw new Error('Browser tidak mendukung getUserMedia. Butuh HTTPS atau localhost.');
  }
  if (isOpen()) closeMic();

  stream = await navigator.mediaDevices.getUserMedia({
    audio: {
      echoCancellation: false,
      noiseSuppression: false,
      autoGainControl: false,
    },
  });

  const Ctx = window.AudioContext || window.webkitAudioContext;
  ctx = new Ctx();
  if (ctx.state === 'suspended') await ctx.resume();

  source = ctx.createMediaStreamSource(stream);
  analyser = ctx.createAnalyser();
  analyser.fftSize = fftSize;
  analyser.smoothingTimeConstant = 0; // data mentah, puncak tidak dihaluskan
  source.connect(analyser);
  buf = new Float32Array(analyser.fftSize);

  return { sampleRate: ctx.sampleRate, fftSize: analyser.fftSize };
}

export function isOpen() {
  return !!analyser;
}

export function sampleRate() {
  return ctx ? ctx.sampleRate : 0;
}

/** Sampel time-domain terbaru (buffer dipakai ulang — salin bila disimpan). */
export function bacaSampel() {
  if (!analyser) throw new Error('Mic belum dibuka.');
  analyser.getFloatTimeDomainData(buf);
  return buf;
}

/** RMS dari sampel terbaru, 0..1. */
export function level() {
  if (!analyser) return 0;
  analyser.getFloatTimeDomainData(buf);
  let s = 0;
  for (let i = 0; i < buf.length; i++) s += buf[i] * buf[i];
  return Math.sqrt(s / buf.length);
}

export function closeMic() {
  try {
    if (stream) stream.getTracks().forEach((t) => t.stop());
  } catch {
    /* abaikan */
  }
  try {
    if (ctx && ctx.state !== 'closed') ctx.close();
  } catch {
    /* abaikan */
  }
  stream = null;
  ctx = null;
  analyser = null;
  source = null;
  buf = null;
}

/** AudioContext aktif (dipakai bersama oleh pembangkit nada). */
export function audioContext() {
  return ctx;
}

// ---------- Perekam kontinu (metode Dua HP) ----------
let proc = null;
let potongan = [];

export function mulaiRekam() {
  if (!ctx || !source) throw new Error('Mic belum dibuka.');
  potongan = [];
  proc = ctx.createScriptProcessor(4096, 1, 1);
  proc.onaudioprocess = (e) => {
    potongan.push(new Float32Array(e.inputBuffer.getChannelData(0)));
  };
  source.connect(proc);
  proc.connect(ctx.destination); // keluaran senyap; perlu agar callback berjalan
}

/** Hentikan rekaman, kembalikan seluruh sampel sebagai satu Float32Array. */
export function hentiRekam() {
  if (proc) {
    try {
      source.disconnect(proc);
    } catch {
      /* abaikan */
    }
    try {
      proc.disconnect();
    } catch {
      /* abaikan */
    }
    proc.onaudioprocess = null;
    proc = null;
  }
  let n = 0;
  for (const p of potongan) n += p.length;
  const out = new Float32Array(n);
  let o = 0;
  for (const p of potongan) {
    out.set(p, o);
    o += p.length;
  }
  potongan = [];
  return out;
}
