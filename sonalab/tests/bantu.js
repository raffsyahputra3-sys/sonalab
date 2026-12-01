// tests/bantu.js
// Helper uji: sinyal sintetis deterministik (agar hasil dapat diulang).

/** Generator acak deterministik (LCG) - 0..1. */
export function acakLCG(benih = 12345) {
  let s = benih >>> 0;
  return () => {
    s = (s * 1103515245 + 12345) >>> 0;
    return s / 4294967296;
  };
}

/**
 * Sinyal sinus + noise putih pada SNR tertentu.
 * SNR didefinisikan pada daya: SNR_dB = 10 log10(P_sinyal / P_noise).
 */
export function sinyalSinus(opts = {}) {
  const {
    freq,
    sampleRate,
    panjang,
    amplitudo = 0.5,
    snrDb = Infinity,
    benih = 12345,
    fasa = 0,
  } = opts;
  const x = new Float64Array(panjang);
  for (let i = 0; i < panjang; i++) {
    x[i] = amplitudo * Math.sin((2 * Math.PI * freq * i) / sampleRate + fasa);
  }
  if (Number.isFinite(snrDb)) {
    const dayaSinyal = (amplitudo * amplitudo) / 2;
    const dayaNoise = dayaSinyal / Math.pow(10, snrDb / 10);
    const sigma = Math.sqrt(dayaNoise);
    const acak = acakLCG(benih);
    for (let i = 0; i < panjang; i++) {
      // noise seragam -1..1 berskala agar variannya = sigma^2 (varian uniform = 1/3)
      x[i] += sigma * Math.sqrt(3) * (acak() * 2 - 1);
    }
  }
  return x;
}
