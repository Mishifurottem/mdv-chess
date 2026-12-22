# Catálogo de sonido (SFX)

Set completo de efectos **originales** de MDVchess / MDV Chess, sintetizados en el
propio repo. Sustituye a los 24 WAV antiguos, que estaban `BLOCKED` por
procedencia no declarada.

## Estado

| Dato | Valor |
|---|---|
| Ubicación | `app/src/main/assets/sfx/` (WAV). `Sounds.kt` prefiere `.ogg` y cae a `.wav`; aquí solo hay `.wav` |
| Archivos | 24 WAV |
| Formato | mono, 44.1 kHz, PCM 16 bits |
| Peso total | **527 KiB** de audio (24 archivos + `README.txt` = 576 KiB en disco) |
| Presupuesto | ≤ 1,5 MB (ideal < 600 KB): **cumple el ideal** |
| Duración total | 6,12 s |
| Procedencia | Síntesis propia. Generador: `tools/generate_sfx.py` (semilla fija, reproducible byte a byte) |
| Pico | −1,5 dBFS en todos, salvo `boot_tick` (−4,4 dBFS, ambiente de fondo) |

Reproducción: `SoundPool` con `maxStreams = 4`, `USAGE_GAME`,
`CONTENT_TYPE_SONIFICATION` (`Sounds.kt`). El arranque usa `MediaPlayer` para el
loop de `boot_tick` y `SoundPool` para `boot_done` (`MainActivity.kt`).

## Cómo regenerar

```sh
python3 tools/generate_sfx.py
```

El script imprime por cada archivo: duración, peso, pico, RMS, ataque, `t-20`,
centroide y balance de bandas. No necesita dependencias fuera de `numpy` y la
librería estándar.

## Catálogo

Volumen = multiplicador que aplica `Sounds.kt` sobre el WAV.

### Jugada

| Archivo | Uso | Vol. | Duración | Síntesis |
|---|---|---|---|---|
| `piece_pickup.wav` | Recoger pieza (`Sfx.PICKUP`) | 0.55 | 0.045 s | Tick de fieltro: ruido BP 1,8–7 kHz (10 ms) + cuerpo 820→620 Hz con 3 armónicos, caída 10 ms |
| `move.wav` | Jugada normal (`Sfx.MOVE`) | 0.75 | 0.080 s | Madera: cuerpo 190→125 Hz (4 armónicos, τ 18 ms) + transitorio de ruido BP 1,2–8,5 kHz |
| `capture.wav` | Captura (`Sfx.CAPTURE`) | 0.85 | 0.170 s | Impacto pesado: seno 150→70 Hz + crack de ruido 0,7–6 kHz + anillo inarmónico 620 Hz; saturación suave |
| `castle.wav` | Enroque (`Sfx.CASTLE`) | 0.75 | 0.190 s | Dos golpes de madera: 230→150 Hz a 0 ms y 160→105 Hz a 65 ms |
| `promote.wav` | Coronación (`Sfx.PROMOTE`) | 0.70 | 0.420 s | Arpegio C5-E5-G5-C6 con campana (armónicos 2/3/4,6), shimmer 4–12 kHz y reverb corta |
| `illegal.wav` | Jugada ilegal (`Sfx.ILLEGAL`) | 0.60 | 0.170 s | Dos zumbidos 130→92 Hz con armónicos impares, LP 1,2 kHz y thud 90→60 Hz; saturación |

### Partida

| Archivo | Uso | Vol. | Duración | Síntesis |
|---|---|---|---|---|
| `check.wav` | Jaque (`Sfx.CHECK`) | 0.65 | 0.360 s | Dos pulsos metálicos: par disonante 784/740 Hz, metal inarmónico 1,56 kHz y pulso grave 110 Hz atenuado; reverb |
| `win.wav` | Victoria (`Sfx.WIN`) | 0.80 | 0.800 s | Arpegio C4-E4-G4-C5-E5 cálido y detunado + pad 130,8 Hz + chispas de ruido; reverb |
| `draw_loss.wav` | Tablas o derrota (`Sfx.DRAW_LOSS`) | 0.70 | 0.800 s | Motivo descendente menor A3-F3-D3 detunado, drone 73,4 Hz tenue y suspiro 0,8–4 kHz; reverb |
| `flag_fall.wav` | Caída de bandera / tiempo (`Sfx.FLAG_FALL`) | 0.75 | 0.170 s | Caída 320→75 Hz + click + flutter de ruido 2,5–8 kHz |

### Reloj y UI

| Archivo | Uso | Vol. | Duración | Síntesis |
|---|---|---|---|---|
| `clock_press.wav` | Pulsar reloj (`Sfx.CLOCK_PRESS`) | 0.60 | 0.035 s | Click mecánico: ruido HP 2 kHz + ping 2,4→2,2 kHz |
| `low_time.wav` | Poco tiempo (`Sfx.LOW_TIME`) | 0.45 | 0.050 s | Blip 1,32 kHz con 2.º armónico, caída 12 ms |
| `ui_tap.wav` | Toque de UI (`Sfx.UI_TAP`) | 0.35 | 0.050 s | Blip redondo 520→480 Hz + tick de ruido 3–10 kHz |
| `ui_tick.wav` | Tick de UI (`Sfx.UI_TICK`) | 0.30 | 0.032 s | Blip 1,15 kHz muy corto (τ 6 ms) |
| `palette_swap.wav` | Cambio de paleta (`Sfx.PALETTE`) | 0.40 | 0.090 s | Swish de ruido BP 1,2–7 kHz + campana 660→1320 Hz |
| `history_step.wav` | Navegar historial (`Sfx.HISTORY`) | 0.30 | 0.030 s | Tick 900 Hz + micro ruido; el `rate` sube/baja según dirección |

### Entrenamiento y biblioteca

| Archivo | Uso | Vol. | Duración | Síntesis |
|---|---|---|---|---|
| `puzzle_step.wav` | Paso de puzzle (`Sfx.PUZZLE_STEP`) | 0.65 | 0.120 s | Pluck 392 Hz con 5 armónicos (τ 30 ms) + tick |
| `puzzle_solved.wav` | Puzzle resuelto (`Sfx.PUZZLE_SOLVED`) | 0.75 | 0.320 s | Arpegio E5-G5-B5-E6 con campana + chispas 6–14 kHz; reverb |
| `pgn_load.wav` | Cargar PGN (`Sfx.PGN_LOAD`) | 0.45 | 0.130 s | Tres ráfagas de “papel” (ruido BP 1,8–9 kHz) + pluck 300 Hz; reverb corta |

### Arranque

| Archivo | Uso | Vol. | Duración | Síntesis |
|---|---|---|---|---|
| `boot_tick.wav` | Ambiente de carga (`MainActivity`, loop con `MediaPlayer`) | 0.55 (código) | 1.200 s | Pad 55/82,5/110/165/220 Hz con LFO de 2,5 Hz + tick 880 Hz cada 0,4 s. **Bucle sin costura**: todas las frecuencias completan ciclos enteros en 1,2 s |
| `boot_done.wav` | Fin de arranque (`MainActivity`, `SoundPool`) | — | 0.500 s | Campana ascendente C5-E5-G5-C6 (4 armónicos); reverb |

### UI sin referencia en código

Se conservan y regeneran como parte del set; hoy ningún consumidor las usa.

| Archivo | Uso previsto | Duración | Síntesis |
|---|---|---|---|
| `ui_back.wav` | Volver | 0.120 s | Blip descendente 700→420 Hz |
| `ui_confirm.wav` | Confirmar | 0.150 s | Dos notas ascendentes 660→990 Hz |
| `ui_toggle.wav` | Alternar | 0.090 s | Click de ruido + blip 820 Hz |

## Decisiones

- **Ubicación real:** la app consume `app/src/main/assets/sfx/`, no
  `res/raw/`. Se mantiene la ruta que usa `Sounds.kt` para no tocar código.
- **.wav en vez de .ogg:** el código acepta ambos. WAV PCM16 evita depender de
  codificadores y cabe de sobra en el presupuesto (527 KiB).
- **Excepción de fundido:** `boot_tick` no lleva fade de salida porque está
  pensado para loop sin costura; su borde coincide con la pendiente natural de
  la onda. El resto termina en cero (últimos 5 ms).
- **Set completo de una vez:** la skill aconseja reemplazar un SFX cada vez,
  pero la tarea pedía sustituir los 24 bloqueados; se regeneran todos juntos.
- **Nombres:** se conservan exactamente los que espera el código (19 del enum
  `Sfx` + 2 de arranque + 3 de UI sin referencia).

## Verificación

- `./gradlew :app:assembleDebug` y `:app:testDebugUnitTest` en verde.
- El generador es determinista: dos ejecuciones dan los mismos SHA-256.
- Todos los WAV son mono, 44.1 kHz, PCM16, sin NaN, sin clipping y con DC ≈ 0.
- **Sin dispositivo ADB conectado** en esta sesión: no se pudo comprobar en
  `logcat` la carga de `SoundPool` ni escuchar los sonidos. Un agente no valida
  oído; falta la escucha humana en el teléfono.
