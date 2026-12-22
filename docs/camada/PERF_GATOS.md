# Medición de rendimiento · pestaña Gatos (release)

**Estado:** medido el 2026-12-22 01:17 sobre el dispositivo de pruebas.

## Objetivo

Medir el coste real de las animaciones de **Biblioteca → Gatos** en un build
**release** con el retrato vectorial integrado y el presupuesto por tier activo.

## Entorno

| Elemento | Valor |
|---|---|
| Dispositivo | Z2464N (Android 15, API 36) — serial enmascarado `324651…` |
| Conexión | ADB por Wi-Fi |
| Pantalla | 900 × 2030 px, densidad 2,5 · **modo activo 60 Hz** (soporta 90/120) |
| Build | `assembleRelease` firmado con la clave debug (misma firma, conserva datos) |
| Herramienta | `dumpsys gfxinfo` + `framestats` |
| Ajuste del sistema | `animator_duration_scale = 0,5` (no se modificó) |
| Fecha | 2026-12-22 01:17 |

Evidencia cruda: [`perf/gatos-release-gfxinfo.txt`](perf/gatos-release-gfxinfo.txt) y
[`perf/partidas-release-gfxinfo.txt`](perf/partidas-release-gfxinfo.txt).

## Protocolo

1. Instalar el release firmado.
2. Navegar a Biblioteca → Gatos.
3. `dumpsys gfxinfo … reset`.
4. Dejar animar 10 s, hacer un scroll corto y esperar 5 s.
5. Capturar `gfxinfo` y `framestats`.
6. Repetir como línea base en Biblioteca → Partidas (pantalla estática).

## Resultados

### Pestaña Gatos (con animaciones)

| Métrica | Valor |
|---|---|
| Frames | 975 |
| Janky frames (métrica moderna) | **0 (0,00 %)** |
| Janky frames (legacy) | 13 (1,33 %) |
| Frame time p50 / p95 / p99 | **18 / 19 / 21 ms** |
| GPU p95 | 5 ms |
| Framestats: UI p95 | 1,0 ms |
| Framestats: draw p95 | 14,1 ms |
| Pipeline | Skia (Vulkan) |

Histograma concentrado en 17–19 ms (475 frames a 18 ms, 306 a 17 ms).

### Línea base · Partidas (estática)

| Métrica | Valor |
|---|---|
| Frames | 306 |
| Janky frames (métrica moderna) | 8 (2,61 %) |
| Frame time p50 / p95 | **8 / 12 ms** |
| Trabajo tras vsync p50 | 7,6 ms |

## Lectura

- La pestaña Gatos cuesta **~10 ms más por frame** que la biblioteca estática.
- El coste está en el **dibujo** (draw p95 14,1 ms), no en composición/UI
  (p95 1,0 ms): el rig y el retrato se dibujan, no se recomponen.
- La GPU solo usa 5 ms: no hay saturación de GPU; el margen está en la emisión de
  dibujo (clips anidados, paths y partículas).
- **Matiz honesto:** el contador moderno de jank da 0 %, pero el frame medio de
  18 ms supera el presupuesto teórico de 16,7 ms a 60 Hz. Se debe tratar como
  “al límite”, no como holgado.

## Advertencias

- `animator_duration_scale = 0,5`: las animaciones corren al doble de velocidad.
- Solo había **1 gato revelado** (+ teaser): la carga de partículas es baja. Con
  más gatos visibles hay que repetir la medición.
- Release sin R8 (configuración por defecto del proyecto).
- Ventana de 10 s + scroll; no se aisló partículas vs retrato.
- No se probó API 26.

## Recomendaciones

1. Repetir con 5–11 gatos presentados antes de subir `animatedCards`.
2. Si el frame time sube, recortar primero partículas y eventos por tier, no la
   identidad del retrato (regla del brief).
3. Vigilar los clips anidados del pelaje: son el candidato más caro del draw.

## Criterio

- p95 de frame time ≤ 16,7 ms a 60 Hz: **no cumplido hoy** (19 ms).
- Jank moderno 0 %: cumplido.
- El siguiente paso no es optimizar a ciegas, sino repetir con más gatos.
