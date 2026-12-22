#!/usr/bin/env python3
"""Genera el set completo de SFX originales de ZYVRAX / MDV Chess.

Síntesis propia con numpy (sin samples de terceros): capas de armónicos con
detune, ruido filtrado espectralmente, envolventes ADSR/percursivas y una
reverb corta de convolución con una IR de ruido decreciente.

Salida: app/src/main/assets/sfx/*.wav (mono, 44.1 kHz, PCM 16 bits).
Los nombres son los que consume el código (Sounds.kt y MainActivity.kt).

Uso: python3 tools/generate_sfx.py
"""
from __future__ import annotations

import math
import os
import wave

import numpy as np

SR = 44100
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "app", "src", "main", "assets", "sfx")


# --------------------------------------------------------------------------
# Utilidades de síntesis
# --------------------------------------------------------------------------
def samples(dur: float) -> int:
    return int(round(dur * SR))


def timeline(dur: float) -> np.ndarray:
    return np.arange(samples(dur), dtype=np.float64) / SR


def env(n: int, a=0.004, d=0.06, s=0.35, r=0.12, curve=1.0) -> np.ndarray:
    """ADSR por interpolación de puntos; `curve` > 1 la hace más percursiva."""
    dur = n / SR
    t = np.array([0.0, a, a + d, max(a + d, dur - r), dur])
    v = np.array([0.0, 1.0, s, s, 0.0])
    t = np.maximum.accumulate(t + np.arange(len(t)) * 1e-7)
    e = np.interp(np.arange(n) / SR, t, v)
    return np.clip(e, 0.0, 1.0) ** curve


def perc(n: int, tau=0.02, attack=0.0015) -> np.ndarray:
    """Envolvente percursiva: ataque corto + caída exponencial."""
    t = np.arange(n) / SR
    e = np.exp(-t / max(tau, 1e-4))
    na = max(1, int(attack * SR))
    e[:na] *= np.linspace(0.0, 1.0, na)
    return e


def tone(dur, f0, f1=None, harms=((1, 1.0),), detune=0.0, curve=1.0, phase=0.0):
    """Suma de armónicos con envolvente de tono opcional y capa detunada."""
    t = timeline(dur)
    n = len(t)
    if f1 is None:
        freq = np.full(n, float(f0))
    else:
        freq = f0 + (f1 - f0) * (t / dur) ** curve
    ph = 2 * np.pi * np.cumsum(freq) / SR + phase
    x = np.zeros(n)
    for k, amp in harms:
        x += amp * np.sin(k * ph + 0.37 * k * k)
        if detune:
            x += 0.4 * amp * np.sin(k * ph * (1 + detune) + 1.13)
    return x


def noise(dur, seed=0) -> np.ndarray:
    rng = np.random.default_rng(seed)
    return rng.standard_normal(samples(dur))


def spectral(x, lo=None, hi=None, order=2) -> np.ndarray:
    """Filtro suave por magnitud FFT (paso alto y/o paso bajo)."""
    n = len(x)
    if n == 0:
        return x
    X = np.fft.rfft(x)
    f = np.fft.rfftfreq(n, 1.0 / SR)
    m = np.ones_like(f)
    if hi is not None:
        m /= np.sqrt(1.0 + (f / hi) ** (2 * order))
    if lo is not None:
        m /= np.sqrt(1.0 + (lo / np.maximum(f, 1e-9)) ** (2 * order))
    return np.fft.irfft(X * m, n=n)


def reverb(x, tau=0.12, mix=0.2, seed=1, hi=6500) -> np.ndarray:
    """Reverb corta: convolución con ruido filtrado de caída exponencial."""
    n = max(1, int(tau * 4 * SR))
    rng = np.random.default_rng(seed)
    ir = rng.standard_normal(n) * np.exp(-np.arange(n) / (tau * SR))
    ir = spectral(ir, hi=hi)
    ir /= math.sqrt(float(np.sum(ir * ir))) + 1e-12
    wet = np.convolve(x, ir)[: len(x)]
    mx = float(np.max(np.abs(x))) + 1e-12
    mw = float(np.max(np.abs(wet))) + 1e-12
    return (1 - mix) * x + mix * wet * (mx / mw)


def layer(dur, *items) -> np.ndarray:
    """Mezcla señales con desplazamiento temporal dentro de `dur`."""
    n = samples(dur)
    out = np.zeros(n)
    for at, sig in items:
        i = samples(at)
        j = min(n, i + len(sig))
        if j > i:
            out[i:j] += sig[: j - i]
    return out


def saturate(x, drive=1.0) -> np.ndarray:
    if drive <= 1.0:
        return x
    return np.tanh(x * drive) / np.tanh(drive)


def knock(dur, f0, f1, tau, seed, click=0.7, lo=1200, hi=8500) -> np.ndarray:
    """Golpe de madera: cuerpo armónico + transitorio de ruido."""
    n = samples(dur)
    body = tone(dur, f0, f1, harms=((1, 1), (2, 0.55), (3, 0.22), (4, 0.08))) * perc(n, tau)
    d = min(dur, 0.014)
    tick = spectral(noise(d, seed) * perc(samples(d), 0.0025), lo=lo, hi=hi)
    return layer(dur, (0.0, body), (0.0, tick * click))


def write(name: str, x, peak=0.84, fade=True) -> float:
    """Normaliza a `peak`, aplica micro-fades y guarda WAV PCM16 mono.

    `peak=0.84` ≈ −1.5 dBFS. El fundido de salida es de 5 ms (regla del repo)
    salvo en bucles sin costura, donde `fade=False`.
    """
    x = np.asarray(x, dtype=np.float64)
    x = x - float(np.mean(x))
    if fade:
        n_in = min(samples(0.0015), len(x) // 4)
        n_out = min(samples(0.005), len(x) // 4)
        if n_in > 0:
            x[:n_in] *= np.linspace(0, 1, n_in)
        if n_out > 0:
            x[-n_out:] *= np.linspace(1, 0, n_out)
    m = float(np.max(np.abs(x)))
    if m > 0:
        x = x / m * peak
    data = (np.clip(x, -1, 1) * 32767).astype("<i2")
    path = os.path.join(OUT_DIR, name + ".wav")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(data.tobytes())
    return len(data) / SR


# --------------------------------------------------------------------------
# Recetas: un sonido por uso real
# --------------------------------------------------------------------------
def piece_pickup():
    dur, n = 0.045, samples(0.045)
    tick = spectral(noise(0.010, 1) * perc(samples(0.010), 0.0015), lo=1800, hi=7000)
    body = tone(dur, 820, 620, harms=((1, 1), (2, 0.25), (3, 0.08))) * perc(n, 0.010)
    return layer(dur, (0.0, tick * 0.5), (0.001, body))


def move():
    return knock(0.08, 190, 125, 0.018, 2)


def capture():
    dur, n = 0.17, samples(0.17)
    thud = tone(dur, 150, 70, harms=((1, 1), (2, 0.6), (3, 0.25), (4, 0.1))) * perc(n, 0.045)
    crack = spectral(noise(0.03, 3) * perc(samples(0.03), 0.004), lo=700, hi=6000)
    ring = tone(0.12, 620, harms=((1, 1), (2.76, 0.4), (5.4, 0.2))) * perc(samples(0.12), 0.03)
    return saturate(layer(dur, (0.0, thud), (0.0, crack * 0.8), (0.005, ring * 0.2)), 1.2)


def castle():
    return layer(
        0.19,
        (0.0, knock(0.09, 230, 150, 0.020, 4)),
        (0.065, knock(0.11, 160, 105, 0.030, 5, click=0.5)),
    )


def promote():
    dur = 0.42
    notes = [(0.00, 523.25), (0.07, 659.25), (0.14, 783.99), (0.21, 1046.5)]
    parts = []
    for at, f in notes:
        d = dur - at
        sig = tone(d, f, harms=((1, 1), (2, 0.45), (3, 0.22), (4.6, 0.1))) * perc(samples(d), 0.09)
        parts.append((at, sig * 0.5))
    n = samples(dur)
    shimmer = spectral(noise(dur, 61) * env(n, 0.05, 0.1, 0.5, 0.2), lo=4000, hi=12000)
    x = layer(dur, *parts, (0.0, shimmer * 0.12))
    return reverb(x, tau=0.14, mix=0.25, seed=21)


def check():
    dur = 0.36

    def sting():
        d, n = 0.18, samples(0.18)
        a = tone(d, 784, harms=((1, 1), (2.4, 0.4), (3.9, 0.25), (5.2, 0.12))) * perc(n, 0.07)
        b = tone(d, 740, harms=((1, 0.9), (2.5, 0.35), (4.1, 0.2))) * perc(n, 0.07)
        low = tone(d, 110, 98, harms=((1, 1), (2, 0.4))) * perc(n, 0.09)
        metal = tone(d, 1560, harms=((1, 1), (2.76, 0.5), (5.1, 0.25))) * perc(n, 0.05)
        return layer(d, (0.0, a * 0.5 + b * 0.45 + low * 0.3 + metal * 0.25))

    x = layer(dur, (0.0, sting()), (0.17, sting()))
    return reverb(x, tau=0.10, mix=0.15, seed=7)


def illegal():
    dur = 0.17

    def buzz():
        d, n = 0.08, samples(0.08)
        b = tone(d, 130, 92, harms=((1, 1), (3, 0.5), (5, 0.3), (7, 0.15))) * perc(n, 0.05)
        b = spectral(b, hi=1200)
        thud = tone(d, 90, 60, harms=((1, 1), (2, 0.5))) * perc(n, 0.06)
        return saturate(b * 0.6 + thud * 0.7, 1.6)

    return layer(dur, (0.0, buzz()), (0.075, buzz() * 0.8))


def win():
    dur = 0.8
    notes = [(0.00, 261.63), (0.07, 329.63), (0.14, 392.0), (0.21, 523.25), (0.32, 659.25)]
    parts = []
    for at, f in notes:
        d = dur - at
        sig = tone(d, f, harms=((1, 1), (2, 0.35), (3, 0.12), (4, 0.05)), detune=0.002) * perc(samples(d), 0.16)
        parts.append((at, sig * 0.45))
    n = samples(dur)
    pad = tone(dur, 130.81, harms=((1, 1), (2, 0.5), (3, 0.2))) * env(n, 0.02, 0.1, 0.5, 0.3)
    sparkle = spectral(noise(dur, 71) * env(n, 0.02, 0.08, 0.3, 0.3), lo=5000, hi=13000)
    x = layer(dur, *parts, (0.0, pad * 0.25), (0.0, sparkle * 0.08))
    return reverb(x, tau=0.18, mix=0.24, seed=22)


def draw_loss():
    dur = 0.8
    notes = [(0.00, 220.0), (0.12, 174.61), (0.24, 146.83)]
    parts = []
    for at, f in notes:
        d = dur - at
        sig = tone(d, f, f * 0.98, harms=((1, 1), (2, 0.3), (3, 0.12), (5, 0.05)), detune=0.003) * perc(samples(d), 0.18)
        parts.append((at, sig * 0.6))
    n = samples(dur)
    low = tone(dur, 73.42, harms=((1, 1), (2, 0.4))) * env(n, 0.03, 0.1, 0.4, 0.3)
    sigh = spectral(noise(dur, 72) * env(n, 0.05, 0.15, 0.3, 0.3), lo=800, hi=4000)
    x = layer(dur, *parts, (0.0, low * 0.15), (0.0, sigh * 0.06))
    return reverb(x, tau=0.18, mix=0.2, seed=23)


def clock_press():
    dur, n = 0.035, samples(0.035)
    click = spectral(noise(dur, 31) * perc(n, 0.004), lo=2000, hi=12000)
    ping = tone(dur, 2400, 2200, harms=((1, 1),)) * perc(n, 0.008)
    return layer(dur, (0.0, click * 0.8), (0.0, ping * 0.4))


def low_time():
    dur, n = 0.05, samples(0.05)
    ping = tone(dur, 1320, harms=((1, 1), (2, 0.2))) * perc(n, 0.012)
    return layer(dur, (0.0, ping))


def flag_fall():
    dur, n = 0.17, samples(0.17)
    fall = tone(dur, 320, 75, harms=((1, 1), (2, 0.4), (3, 0.2)), curve=0.6) * perc(n, 0.05)
    click = spectral(noise(0.02, 33) * perc(samples(0.02), 0.003), lo=1500, hi=9000)
    flutter = spectral(noise(dur, 34) * env(n, 0.002, 0.03, 0.15, 0.1), lo=2500, hi=8000)
    return layer(dur, (0.0, fall), (0.0, click * 0.6), (0.0, flutter * 0.15))


def ui_tap():
    dur, n = 0.05, samples(0.05)
    blip = tone(dur, 520, 480, harms=((1, 1), (2, 0.3), (3, 0.1))) * perc(n, 0.012)
    tick = spectral(noise(0.006, 41) * perc(samples(0.006), 0.0015), lo=3000, hi=10000)
    return layer(dur, (0.0, blip), (0.0, tick * 0.25))


def ui_tick():
    dur, n = 0.032, samples(0.032)
    blip = tone(dur, 1150, harms=((1, 1), (2, 0.2))) * perc(n, 0.006)
    return layer(dur, (0.0, blip))


def palette_swap():
    dur, n = 0.09, samples(0.09)
    swish = spectral(noise(dur, 51) * env(n, 0.005, 0.02, 0.3, 0.05), lo=1200, hi=7000)
    chime = tone(dur, 660, 1320, harms=((1, 1), (2, 0.3))) * perc(n, 0.02)
    return layer(dur, (0.0, swish * 0.7), (0.0, chime * 0.4))


def puzzle_step():
    dur, n = 0.12, samples(0.12)
    pluck = tone(dur, 392, 380, harms=((1, 1), (2, 0.5), (3, 0.3), (4, 0.15), (5, 0.08))) * perc(n, 0.03)
    tick = spectral(noise(0.008, 42) * perc(samples(0.008), 0.0015), lo=3000, hi=9000)
    return layer(dur, (0.0, pluck), (0.0, tick * 0.2))


def puzzle_solved():
    dur = 0.32
    notes = [(0.00, 659.25), (0.06, 783.99), (0.12, 987.77), (0.18, 1318.5)]
    parts = []
    for at, f in notes:
        d = dur - at
        sig = tone(d, f, harms=((1, 1), (2, 0.4), (3, 0.2), (4.6, 0.08))) * perc(samples(d), 0.08)
        parts.append((at, sig * 0.45))
    n = samples(dur)
    sparkle = spectral(noise(dur, 81) * env(n, 0.01, 0.05, 0.2, 0.2), lo=6000, hi=14000)
    x = layer(dur, *parts, (0.0, sparkle * 0.1))
    return reverb(x, tau=0.11, mix=0.2, seed=24)


def pgn_load():
    dur = 0.13
    n = samples(dur)
    parts = []
    for i, at in enumerate((0.0, 0.035, 0.07)):
        d = 0.02
        burst = spectral(noise(d, 90 + i) * perc(samples(d), 0.006), lo=1800, hi=9000)
        parts.append((at, burst * 0.3))
    pluck = tone(0.10, 300, harms=((1, 1), (2, 0.3), (3, 0.1))) * perc(samples(0.10), 0.02)
    x = layer(dur, *parts, (0.01, pluck * 0.5))
    return reverb(x, tau=0.05, mix=0.1, seed=25)


def history_step():
    dur, n = 0.03, samples(0.03)
    blip = tone(dur, 900, harms=((1, 1), (2, 0.15))) * perc(n, 0.005)
    tick = spectral(noise(0.006, 43) * perc(samples(0.006), 0.0015), lo=3000, hi=9000)
    return layer(dur, (0.0, blip), (0.0, tick * 0.2))


def boot_tick():
    """Ambiente de carga de 1,2 s pensado para loop sin costura.

    Todas las frecuencias (55, 82.5, 110, 165, 220 Hz y LFO de 2,5 Hz) caben un
    número entero de ciclos en 1,2 s, así que el final coincide con el inicio.
    """
    dur = 1.2
    t = timeline(dur)
    lfo = 0.55 + 0.45 * np.sin(2 * np.pi * 2.5 * t - np.pi / 2)
    pad = (
        np.sin(2 * np.pi * 55 * t)
        + 0.55 * np.sin(2 * np.pi * 110 * t)
        + 0.30 * np.sin(2 * np.pi * 82.5 * t)
        + 0.16 * np.sin(2 * np.pi * 165 * t)
        + 0.08 * np.sin(2 * np.pi * 220 * t)
    )
    tick = np.sin(2 * np.pi * 880 * t) * np.exp(-((t % 0.4) / 0.03)) * 0.08
    return pad * (0.4 + 0.6 * lfo) + tick


def boot_done():
    dur = 0.5
    notes = [(0.00, 523.25), (0.08, 659.25), (0.16, 783.99), (0.24, 1046.5)]
    parts = []
    for at, f in notes:
        d = dur - at
        sig = tone(d, f, harms=((1, 1), (2, 0.3), (3, 0.15), (4.2, 0.08))) * perc(samples(d), 0.12)
        parts.append((at, sig * 0.5))
    return reverb(layer(dur, *parts), tau=0.15, mix=0.22, seed=26)


def ui_back():
    dur, n = 0.12, samples(0.12)
    blip = tone(dur, 700, 420, harms=((1, 1), (2, 0.25), (3, 0.08))) * perc(n, 0.025)
    return layer(dur, (0.0, blip))


def ui_confirm():
    dur = 0.15
    a = tone(0.07, 660, harms=((1, 1), (2, 0.3))) * perc(samples(0.07), 0.02)
    b = tone(0.08, 990, harms=((1, 1), (2, 0.3))) * perc(samples(0.08), 0.025)
    return layer(dur, (0.0, a * 0.6), (0.05, b * 0.6))


def ui_toggle():
    dur, n = 0.09, samples(0.09)
    click = spectral(noise(0.008, 44) * perc(samples(0.008), 0.0015), lo=2500, hi=10000)
    blip = tone(dur, 820, harms=((1, 1), (2, 0.2))) * perc(n, 0.015)
    return layer(dur, (0.0, click * 0.3), (0.0, blip * 0.6))


# --------------------------------------------------------------------------
# Catálogo y ejecución
# --------------------------------------------------------------------------
# nombre -> (receta, pico de normalización, ¿micro-fade?)
RECIPES = {
    "piece_pickup": (piece_pickup, 0.84, True),
    "move": (move, 0.84, True),
    "capture": (capture, 0.84, True),
    "castle": (castle, 0.84, True),
    "promote": (promote, 0.84, True),
    "check": (check, 0.84, True),
    "illegal": (illegal, 0.84, True),
    "win": (win, 0.84, True),
    "draw_loss": (draw_loss, 0.84, True),
    "clock_press": (clock_press, 0.84, True),
    "low_time": (low_time, 0.84, True),
    "flag_fall": (flag_fall, 0.84, True),
    "ui_tap": (ui_tap, 0.84, True),
    "ui_tick": (ui_tick, 0.84, True),
    "palette_swap": (palette_swap, 0.84, True),
    "puzzle_step": (puzzle_step, 0.84, True),
    "puzzle_solved": (puzzle_solved, 0.84, True),
    "pgn_load": (pgn_load, 0.84, True),
    "history_step": (history_step, 0.84, True),
    "boot_tick": (boot_tick, 0.6, False),
    "boot_done": (boot_done, 0.84, True),
    "ui_back": (ui_back, 0.84, True),
    "ui_confirm": (ui_confirm, 0.84, True),
    "ui_toggle": (ui_toggle, 0.84, True),
}


def metrics(path):
    """Mide el WAV entregado: pico, RMS, ataque, t-20, centroide y bandas."""
    with wave.open(path, "rb") as w:
        assert w.getnchannels() == 1 and w.getframerate() == SR and w.getsampwidth() == 2
        x = np.frombuffer(w.readframes(w.getnframes()), "<i2").astype(np.float64) / 32768
    env = np.convolve(np.abs(x), np.ones(256) / 256, mode="same")
    epeak = float(env.max()) + 1e-12
    t = np.arange(len(x)) / SR
    attack = float(t[int(np.argmax(env >= 0.9 * epeak))])
    below = np.where((t > attack) & (env <= 0.1 * epeak))[0]
    t20 = (float(t[below[0]]) - attack) if len(below) else float("nan")
    X = np.abs(np.fft.rfft(x))
    f = np.fft.rfftfreq(len(x), 1.0 / SR)
    centroid = float((f * X).sum() / (X.sum() + 1e-9))
    power = X ** 2
    bands = {}
    for label, lo, hi in (("low", 60, 250), ("lowmid", 250, 1000),
                         ("mid", 1000, 4000), ("high", 4000, 10000)):
        bands[label] = round(100 * float(power[(f >= lo) & (f < hi)].sum()) / (float(power.sum()) + 1e-9))
    rms = float(np.sqrt(np.mean(x ** 2)))
    peak = float(np.abs(x).max())
    return {
        "peak_db": round(20 * math.log10(peak + 1e-9), 1),
        "rms_db": round(20 * math.log10(rms + 1e-9), 1),
        "attack_ms": round(attack * 1000, 1),
        "t20_ms": round(t20 * 1000, 1) if t20 == t20 else float("nan"),
        "centroid_hz": round(centroid),
        "bands": bands,
    }



def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    total = 0.0
    print(f"Generando {len(RECIPES)} SFX en {OUT_DIR}")
    for name, (recipe, peak, fade) in RECIPES.items():
        dur = write(name, recipe(), peak=peak, fade=fade)
        total += dur
        path = os.path.join(OUT_DIR, name + ".wav")
        kib = os.path.getsize(path) / 1024
        m = metrics(path)
        bands = " ".join(f"{k}={v}%" for k, v in m["bands"].items())
        print(f"  {name:<14} {dur:5.2f}s {kib:6.1f} KiB  "
              f"peak={m['peak_db']:5.1f}dB rms={m['rms_db']:5.1f}dB "
              f"atk={m['attack_ms']:5.1f}ms t20={m['t20_ms']:6.1f}ms "
              f"cen={m['centroid_hz']:5d}Hz {bands}")
    print(f"Total: {total:.2f}s de audio")


if __name__ == "__main__":
    main()
