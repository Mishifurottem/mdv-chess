# Informe del turno nocturno · 2026-12-21 23:25 → 2026-12-22 06:15

**Estado:** cerrado. Todo local, **sin push a GitHub**.
**HEAD app:** `75a84be` · **Motor C++:** `0e5b3a3` (repo aparte `mdv-chess-engine-lab`).

## Verificación final

| Comprobación | Resultado |
|---|---|
| `:app:assembleRelease` | BUILD SUCCESSFUL |
| Suite JVM (`:app:testDebugUnitTest`) | **417 tests · 0 fallos · 1 saltado** |
| APK release firmado (clave debug) | `dist/MDV-Chess-v12-night-release.apk` · 10.076.659 B · firma verificada |
| Suite instrumentada / instalación | **NO ejecutadas al cierre**: el teléfono está desconectado |
| Última evidencia en dispositivo | 22:39 · instrumentada 7/7 en verde · mediciones 23:10–01:20 |

## Entregas por frente

### Rework botánico (`ses_d6520c…` → continuación `ses_d634b4…`)
- **F2**: sistema de diseño, tokens, motion, temas, plantas y gatos documentados.
- **F3**: tokens + **Dark Botanical** y **White Botanical**; selector principal con solo los dos botánicos + modo sistema; los 23 temas heredados y el personalizado movidos a “Avanzado · temas heredados”; White Botanical por defecto, persistente; tests de contraste, política y persistencia.
- **F4**: primitivas Mdv (botón, interruptor, badge, progreso), filas de lista, iconografía propia, Ajustes migrados, Biblioteca con las primitivas y panel héroe con forma de hoja.
- **F5**: tokens de movimiento, presión física, modo congelado para QA, diálogos animados, transiciones del asistente y arranque vivo.
- **F7**: viento stop-motion con fase ambiental, carácter propio por sección y reutilización de paths.
- **F8 parcial**: build debug + release, suite e informe QA sin dispositivo (`docs/rework/`).
- **F6 pendiente**: integración de los gatos en producción (requiere coordinación con La camada).

### Rendimiento UI (`ses_d6468…`)
- Prefetch de la página entrante (`838f7d1`), **medido antes/después** y conservado.
- I/O fuera del hilo principal, Biblioteca con lista perezosa, Análisis sin recálculo por emisión, micro-fluidez, tablero en dos capas sin asignaciones por frame, infraestructura de medición.

### La camada (`ses_d657…`)
- Ronda completa de caracterización + retrato v2 + QA (`docs/camada/QA_REPORT_CARACTER.md`).
- Integración del retrato vectorial en la pestaña Gatos de producción.
- `CatsSection` abre Room en IO; movimiento reducido respetado; medición release de la pestaña Gatos documentada.

### SFX (`ses_d639…`)
- **24 WAV originales** sintetizados (numpy), 527 KiB en total, reemplazando los assets bloqueados por procedencia.
- Catálogo, procedencia y hashes en `docs/sonido/CATALOGO.md`; script generador en `tools/`.

### Motor C++ (`ses_d63b8…`, repo aparte)
- Perft exacto: startpos d5 = 4.865.609 · Kiwipete d4 = 4.085.603 · finales d5 = 674.624 · promociones d4 = 422.333 · en passant/clavadas d4 = 2.103.487 · medio juego d4 = 3.894.594.
- Benchmark depth 8 (100 FENs, TT 32 MB limpia, media de 3 pasadas): baseline 139.129.443 nodos · 25.385,5 ms · 5.480.656 NPS · FH1 88,89 %.
- **P-SEE**: +0,001 % nodos → descartado (±1 %). **Taint** (orden + extensión): +5,53 % nodos → descartado por regresión; la ablación solo-orden queda neutra (+0,06 %). Ninguno sobrevive.
- Compilar: `g++ -O3 -std=c++17 -DNDEBUG -pthread src/*.cpp -o bin/engine_base` (o `make base`); en Termux, `clang++` con los mismos flags.

## Mediciones en dispositivo (Z2464N, release)

| Medición | Resultado |
|---|---|
| Arranque en frío (5×) | mediana **628 ms** (23:10) · mediana **383 ms** (01:20, no atribuido a ningún cambio) |
| Prefetch, peor frame de UI | **32,3 → 11,0 ms**; frames con UI > 10 ms: **5 → 1**; p50 1,52 → 1,40 ms |
| Pestaña Gatos quieta (4 s) | UI p50 0,53 ms · p95 1,13 ms |
| Suite instrumentada | 7/7 en verde (22:39) |

> Nota: el `gfxinfo` en build debug (93,5 % janky a las 22:00) no es evidencia válida; la regla del repo es medir en release.

## Pendiente para la mañana

- [x] **Reconectar el teléfono** → APK final instalado, suite instrumentada 7/7 y medición de cierre (2026-12-22 10:03).
- [ ] F6: gatos en producción con el sistema visual nuevo.
- [ ] U1: decidir el calentamiento de arranque de 10 s.
- [ ] Video promocional: falta material del usuario (video de referencia, grabación, música).
- [ ] API 26 real no probada.

## Verificación final en dispositivo · 2026-12-22 10:03

El teléfono se reconectó por USB por la mañana y se completó lo pendiente:

| Comprobación | Resultado |
|---|---|
| Suite instrumentada (`connectedDebugAndroidTest`) | **7/7 tests en verde** · BUILD SUCCESSFUL en 44 s |
| APK final instalado | `dist/MDV-Chess-v12-night-release.apk` (release firmado con clave debug, datos conservados) |
| Backup de datos previo a los tests | `/tmp/opencode/adb/mdv-data-20261222-100305.tar` (644 KiB) |
| Arranque en frío final (5×) | 417 / 440 / 607 / 354 / 357 ms → **mediana 417 ms** |
| Swipe final (120 frames) | UI p50 **0,96 ms** · p95 **1,89 ms** · peor 60,47 ms · jank 7,5 % por métrica total a 120 Hz |

## Cómo probar por ADB

```sh
adb devices
adb install -r dist/MDV-Chess-v12-night-release.apk   # conserva datos si la firma coincide
adb shell am start -W -n mdv.chess.app/.MainActivity
tools/perf-capture.sh startup -n 5
tools/perf-capture.sh frames swipe -- sh -c 'for i in 1 2 3; do adb shell input swipe 800 300 100 300 200; sleep 1; done'
```

## Contexto de orquestación

Sesiones, roles y modelos en `docs/orquestacion/SESIONES.md`; reglas y frentes de la noche en `docs/orquestacion/TURNO_NOCTURNO.md`.
