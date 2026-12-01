// src/audio/tone.js
// Pembangkit nada (OscillatorNode) untuk nada referensi / kalibrasi.
// WAJIB: peringatan pendengaran + batas volume (ROADMAP-MVP §6).

export const PERINGATAN_DENGAR =
  'Hati-hati: jangan dekatkan speaker ke telinga. Mulai dari volume rendah.';

/** Batas amplitudo maksimum yang boleh dipakai UI. */
export const BATAS_VOLUME = 0.2;
export const VOLUME_BAWAAN = 0.08;

let ctx = null;
let osc = null;
let gain = null;

export function setContext(audioCtx) {
  ctx = audioCtx;
}

function konteks() {
  if (!ctx) {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    ctx = new Ctx();
  }
  return ctx;
}

export function playTone(freq, opts = {}) {
  const volume = Math.min(opts.volume ?? VOLUME_BAWAAN, BATAS_VOLUME);
  const c = konteks();
  if (c.state === 'suspended') c.resume();
  stopTone();
  osc = c.createOscillator();
  gain = c.createGain();
  osc.type = 'sine';
  osc.frequency.value = freq;
  gain.gain.value = volume;
  osc.connect(gain);
  gain.connect(c.destination);
  osc.start();
  if (opts.durationMs) {
    setTimeout(() => stopTone(), opts.durationMs);
  }
  return { freq, volume };
}

export function tuneTone(freq) {
  if (osc) osc.frequency.value = freq;
}

export function stopTone() {
  if (osc) {
    try {
      osc.stop();
    } catch {
      /* sudah berhenti */
    }
    try {
      osc.disconnect();
    } catch {
      /* abaikan */
    }
    osc = null;
  }
  if (gain) {
    try {
      gain.disconnect();
    } catch {
      /* abaikan */
    }
    gain = null;
  }
}

export function isTonePlaying() {
  return !!osc;
}

/** Bunyikan satu buffer sampel (mis. chirp) sekali, volume dibatasi BATAS_VOLUME. */
export function playBuffer(samples, sampleRate, volume = BATAS_VOLUME) {
  const c = konteks();
  if (c.state === 'suspended') c.resume();
  const buf = c.createBuffer(1, samples.length, sampleRate);
  buf.getChannelData(0).set(samples);
  const src = c.createBufferSource();
  const g = c.createGain();
  g.gain.value = Math.min(volume, BATAS_VOLUME);
  src.buffer = buf;
  src.connect(g);
  g.connect(c.destination);
  src.start();
  src.onended = () => {
    try {
      src.disconnect();
      g.disconnect();
    } catch {
      /* abaikan */
    }
  };
}
