---
name: SFX procedural
description: Diseña, sintetiza y verifica efectos de sonido con código (numpy + librería estándar) para los SFX de ZYVRAX, midiendo el WAV en vez de escucharlo. Usar al crear, sustituir o ajustar archivos de app/src/main/assets/sfx/.
---

# SFX procedural

## Origen

Adaptado de la skill pública **procedural-sfx** de bianbianzhu
(https://github.com/bianbianzhu/procedural-sfx), que sintetiza SFX con
numpy/scipy y los mezcla bajo vídeo. Esta versión se recorta a lo que sirve en
este repo: generar y medir WAV sueltos para `SoundPool`.

## Alcance

Lo que conserva:

- El modelo de tres capas (ataque, cuerpo, cola) y la idea de material → receta.
- La regla de oro: un sonido no se juzga por intuición; se mide y se pide escucha.
- La variación por repetición (aquí ya la hace el `rate` de `SoundPool`).

Lo que se descarta a propósito:

- scipy y soundfile no están instalados; ffmpeg existe en ~/android-dev/toolchain/ffmpeg/ffmpeg (fuera de PATH). Solo hay numpy
  (2.4.6) y la librería estándar. No los pidas ni los instales.
- Mezcla bajo vídeo, masterizado a LUFS, muxing y las 18 recetas del original.
- Foley fotorrealista: aquí son sonidos estilizados de app.

No es una guía de música ni una biblioteca de samples.

## Dónde vive el audio

- Reproductor: `app/src/main/java/mdv/chess/app/ui/Sounds.kt`.
  `SoundPool` con `maxStreams = 4`, `USAGE_GAME`, `CONTENT_TYPE_SONIFICATION`;
  el `rate` se limita a 0.5–2 y ya varía ±3–6 % en varias jugadas.
- Assets: `app/src/main/assets/sfx/` (WAV; si existe un `.ogg` con el mismo
  nombre, tiene prioridad).
- `app/src/main/assets/sfx/README.txt`: los WAV actuales son placeholders
  generados por script; se prefieren mono 44.1 kHz.
- Procedencia: `docs/ASSET_PROVENANCE.md` marca los WAV actuales como
  `BLOCKED` (sin evidencia de licencia) y el registro máquina-legible está en
  `ASSET_LICENSES.csv`.

## Reglas del proyecto

1. **Cero dependencias nuevas** en la app. numpy es solo herramienta de
   desarrollo; el único artefacto que entra al repo es el WAV.
2. **Offline y original**: nada de descargar samples. Un sonido sintetizado aquí
   es propio y puede desbloquear el asset; al final, actualiza la procedencia.
3. **Reproducible**: semilla fija; dos ejecuciones del mismo script deben dar el
   mismo archivo byte a byte.
4. **Se mide antes de entregar**: pico, RMS, ataque, decaimiento, centroide y
   balance de bandas. El agente no puede “oír”; sin dispositivo, dilo.
5. **Un archivo a la vez**: reemplaza solo el SFX pedido; no borres ni renombres
   los demás.
6. **No se toca código de la app desde este skill**: si hace falta un `Sfx`
   nuevo, se propone aparte.

## Modelo de tres capas

Casi todo efecto es la suma de tres capas, después saturación suave (opcional) y
normalización:

| Capa | Duración | Trabajo | Ingrediente habitual |
|---|---|---|---|
| Ataque | 1–10 ms | Dice qué material golpea | Ruido pasado-alto × exponencial muy corta (tau 1–4 ms) |
| Cuerpo | 10–150 ms | Peso, tamaño, resonancia | Senos en frecuencias resonantes (a menudo bajando) o ruido filtrado, tau 10–100 ms |
| Cola | 0.2–2 s | Espacio y distancia | Ruido filtrado con envolvente larga al 10–30 %, o eco corto |

Construye y mide una capa a la vez. La mayoría de los “suena mal” son una capa
demasiado fuerte.

## De la descripción a la receta

1. Escribe una frase: *qué golpea qué, cuánto mide, en qué espacio*. Ejemplo:
   “una ficha de madera se asienta en un tablero vacío”.
2. Sepárala en capas: click del borde (ataque), cuerpo de la madera, sala corta.
3. Elige ingredientes por material, no por nombre de la acción: “una ficha
   cayendo” y “una llave cayendo” son ambos impactos pequeños de material duro.
4. La duración total es la de la cola; no generes arrays más largos.
5. Renderiza, mide y ajusta.

| Material | Ingrediente |
|---|---|
| Madera (pieza, tablero) | Ruido BP 300–2500 Hz + un seno 150–400 Hz, tau 10–30 ms |
| Plástico duro (ficha, botón) | Ruido HP > 2.5 kHz + 2–3 senos 1.5–5 kHz, tau ~10 ms |
| Metal pequeño (jaque, reloj) | Senos inarmónicos 2–8 kHz, tau 0.1–0.5 s; los agudos caen antes |
| Cuero o tela (captura suave) | Ruido LP < 1 kHz, ataque lineal 5–10 ms, sin capa aguda |
| Aire (whoosh, deshacer) | Ruido BP con centro en movimiento, fundido sin² |
| Presión (golpe fuerte) | Ruido LP < 600 Hz + seno 40–90 Hz bajando, saturación |
| Sci-fi o error | Barridos de seno o sierra, pares desafinados, AM 30–80 Hz |

Qué número cambia qué:

| Para que suene… | Cambia |
|---|---|
| Más nítido, duro | Ataque más corto; sube el HP del ataque (2.5 → 4 kHz) |
| Más apagado, lejano | LP de todo (300–800 Hz); quita el ataque; baja nivel |
| Más pesado, grande | Seno 40–90 Hz en el cuerpo y que baje (`f0 → 0.7·f0`) |
| Más “material” | Cambia el cuerpo de ruido por 2–5 senos inarmónicos |
| Más sala | Cola más larga y fuerte; eco 50–300 ms con feedback 0.3–0.5 |
| Más agresivo | Más saturación (drive 2 → 5) y más ataque |
| Más caricatura | Menos ruido, más barridos puros y glissandos exagerados |

## Formato de salida

- Mono, 44100 Hz, PCM 16 bits.
- Pico ≤ −1 dBFS; sin DC; los últimos 5 ms siempre a cero.
- Duración por familia: UI 30–150 ms; jugada 80–250 ms; captura/jaque
  150–400 ms; victoria o derrota 0.8–2 s.

## Esqueleto (numpy + stdlib)

```python
import numpy as np, wave
SR = 44100

def env_exp(d, tau):
    t = np.arange(int(d * SR)) / SR
    return np.exp(-t / tau).astype(np.float32)

def noise(d, seed=0):
    return np.random.default_rng(seed).standard_normal(int(d * SR)).astype(np.float32)

def band(x, lo, hi):
    X = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    X[(f < lo) | (f > hi)] = 0
    return np.fft.irfft(X, len(x)).astype(np.float32)

def sweep(f0, f1, d):
    t = np.arange(int(d * SR)) / SR
    return np.sin(2 * np.pi * np.cumsum(np.linspace(f0, f1, len(t))) / SR).astype(np.float32)

def write_wav(path, x, peak_db=-1.0):
    x = np.asarray(x, np.float32)
    x -= x.mean()                                    # sin DC
    x *= 10 ** (peak_db / 20) / max(np.abs(x).max(), 1e-9)
    n = min(int(0.005 * SR), len(x))
    x[-n:] *= np.linspace(1, 0, n)                     # sin click final
    pcm = np.clip(x * 32767, -32768, 32767).astype("<i2")
    with wave.open(path, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(pcm.tobytes())
```

Ejemplo mínimo (`ui_tap`, click de plástico):

```python
d = 0.06
click = band(noise(d, 1), 2500, 9000) * env_exp(d, 0.004)
body = np.sin(2 * np.pi * 3200 * np.arange(int(d * SR)) / SR) * env_exp(d, 0.012)
write_wav("ui_tap.wav", 0.8 * click + 0.5 * body)
```

## Medir sin oído

```python
def metrics(path):
    with wave.open(path, "rb") as w:
        assert w.getnchannels() == 1 and w.getframerate() == SR and w.getsampwidth() == 2
        x = np.frombuffer(w.readframes(w.getnframes()), "<i2").astype(np.float32) / 32768
    env = np.convolve(np.abs(x), np.ones(32) / 32, mode="same")   # envolvente suavizada
    peak = np.abs(x).max()
    t = np.arange(len(x)) / SR
    attack = t[np.argmax(env >= 0.9 * peak)]
    below = np.where((t > attack) & (env <= peak * 0.1))[0]
    t20 = (t[below[0]] - attack) if len(below) else float("nan")
    X = np.abs(np.fft.rfft(x)); f = np.fft.rfftfreq(len(x), 1 / SR)
    centroid = (f * X).sum() / (X.sum() + 1e-9)
    bands = {}
    for name, lo, hi in [("sub", 0, 60), ("low", 60, 250), ("lowmid", 250, 1000),
                         ("mid", 1000, 4000), ("high", 4000, 10000), ("air", 10000, SR / 2)]:
        bands[name] = round(100 * (X[(f >= lo) & (f < hi)] ** 2).sum() / (X ** 2).sum())
    return dict(peak_db=round(20 * np.log10(peak + 1e-9), 1),
                attack_ms=round(attack * 1000, 1), t20_ms=round(t20 * 1000, 1),
                centroid_hz=round(centroid), bands=bands)
```

Objetivos aproximados (heurística para detectar errores, no reglas):

| Sonido | Ataque | t-20 | Centroide | Energía sobre todo en |
|---|---|---|---|---|
| UI tap / click | < 2 ms | 10–60 ms | 2.5–6 kHz | mid |
| Movimiento de pieza | < 5 ms | 30–120 ms | 0.5–2.5 kHz | lowmid / mid |
| Captura | < 3 ms | 60–200 ms | 0.8–3 kHz | lowmid / mid |
| Jaque (metal) | < 2 ms | 150–600 ms | 1–4 kHz | mid / high |
| Tick de reloj | < 2 ms | 10–40 ms | 3–6 kHz | high / mid |
| Fin de partida | < 10 ms | 400 ms–1.5 s | 0.8–3 kHz | mid |

Banderas rojas:

- `t20_ms` mayor que la duración: el sonido sigue fuerte cuando el array corta.
- Pico − RMS > 25 dB en un sonido sostenido: es demasiado picudo.
- Centroide o bandas muy fuera de la fila: falta una capa o sobra otra.
- DC apreciable o última muestra distinta de cero: se oirá un click.

## Flujo de trabajo

1. **Referencia**: mide el WAV actual con el mismo analizador y anota sus
   métricas. Sirve para igualar nivel; no lo sobrescribas todavía.
2. **Frase**: describe qué golpea qué, tamaño y espacio.
3. **Capas**: diseña en `/tmp/opencode/sfx/`, midiendo cada capa.
4. **Medición**: compara con la tabla y con la referencia; itera.
5. **Entrega**: copia el WAV a `app/src/main/assets/sfx/`, compila
   (`./gradlew :app:assembleDebug`) y pide al usuario que lo escuche en el
   dispositivo. Un agente no valida oído.
6. **Procedencia**: si el asset pasa a ser propio, actualiza
   `docs/ASSET_PROVENANCE.md` y `ASSET_LICENSES.csv` (hash incluido, con el
   formato que ya usa el CSV).
7. **Nada de commit ni push** sin decisión explícita del usuario.

## Checklist final

- [ ] El nombre coincide exactamente con el `Sfx` de `Sounds.kt`.
- [ ] Mono, 44100 Hz, PCM 16 bits; pico ≤ −1 dBFS.
- [ ] Sin DC, sin clipping, termina en cero.
- [ ] Duración dentro de su familia.
- [ ] Ataque, t-20, centroide y bandas medidos y dentro de rango.
- [ ] Nivel comparable al asset de referencia (no más fuerte).
- [ ] `assembleDebug` en verde y escucha pedida al usuario.
- [ ] Sin cambios de código de la app ni dependencias nuevas.
