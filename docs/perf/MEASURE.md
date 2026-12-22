# Cómo medir rendimiento y fluidez

Protocolo reproducible para validar cambios de rendimiento **en release** y en un
dispositivo real. Sin dispositivo no hay medición: los números de debug no
representan la app (ver `docs/agent-lessons.md`, 2026-12-21).

## 0. Requisitos

- `adb` con un dispositivo conectado (`adb devices` debe listar uno).
- `python3` (ya lo usan otras herramientas del repo).
- APK **release** instalado. Para conservar los datos del dispositivo se firma
  con la clave de debug (ver la lección de 2026-12-21).
- Ningún build de Gradle en paralelo (máquina de poca RAM).

Comprobar el dispositivo:

```sh
adb devices        # una línea "device"
```

## 1. Script de captura

`tools/perf-capture.sh` automatiza arranque y frames. Guarda los resultados en
`build/perf/` (no se commitea).

```sh
# Arranque en frío, 5 ejecuciones
tools/perf-capture.sh startup -n 5

# Frames durante un escenario automatizable
tools/perf-capture.sh frames swipe-rapido -- adb shell input swipe 900 1200 200 1200 150

# Frames durante un escenario manual (tú interactúas)
tools/perf-capture.sh frames tablero --manual

# Volver a resumir una captura guardada
tools/perf-capture.sh summary build/perf/frames-tablero-....framestats.txt
```

Variables de entorno: `ANDROID_SERIAL` (si hay varios dispositivos; nunca se
imprime), `MDV_PKG` (por defecto `mdv.chess.app`), `MDV_OUT` (salida),
`ADB` (ruta al binario).

> **Estado:** el script se entrega sin probar en dispositivo (no había ninguno
> conectado al escribirlo). Solo se verificó su sintaxis con `sh -n`. La primera
> ejecución real debe hacerse en el equipo de pruebas y anotarse aquí.

## 2. Qué mide

- **startup:** `am start -W` tras `force-stop`; `TotalTime` = tiempo hasta la
  primera pantalla dibujada, `WaitTime` incluye lo que espera el lanzador.
  Sin root no se puede vaciar la caché de disco: es un frío "de proceso", no de
  sistema de archivos. Se repite 5 veces y se usa la mediana.
- **frames:** `dumpsys gfxinfo <pkg> framestats` entre el reinicio del contador y
  el final del escenario. El script calcula:
  - `total`: `FrameCompleted − IntendedVsync` (frame completo).
  - `ui`: `SyncQueued − PerformTraversalsStart` (medida, layout y dibujo en el
    hilo de UI, sin espera de vsync ni de GPU).
  - `jank`: frames con `total > 1,5 × periodo de vsync`.
  - percentiles p50/p95/p99/peor y un CSV por frame.

El periodo de vsync se deduce de la propia captura (mediana entre vsyncs
consecutivos), así que funciona igual en pantallas de 60/90/120 Hz.

## 3. Escenarios

Preparar la app en el estado inicial de cada escenario. Repetir 3 veces y
quedarse con la mediana.

### S1 · Arranque en frío

```sh
tools/perf-capture.sh startup -n 5
```

Objetivo: `TotalTime` ≤ 2,0 s (ideal ≤ 1,5 s).

### S2 · Swipe de la cinta

`wm size` da la resolución; en 1080×2400:

```sh
# lento (400 ms)
tools/perf-capture.sh frames cinta-lento -- adb shell input swipe 900 1200 200 1200 400
# rápido (150 ms)
tools/perf-capture.sh frames cinta-rapido -- adb shell input swipe 900 1200 200 1200 150
```

Objetivo: p95 ≤ 16,7 ms, p99 ≤ 32 ms, ningún frame > 50 ms, `ui` p95 ≤ 8 ms.

### S3 · Tablero con jugada

Entrar en Jugar, empezar una partida y mover una pieza justo después de lanzar:

```sh
tools/perf-capture.sh frames tablero-movimiento --manual
```

Objetivo: todos los frames ≤ 16,7 ms y `ui` < 8 ms durante los 220 ms de animación.

### S4 · Importar PGN

En Analizar, importar un PGN de ~120 jugadas:

```sh
tools/perf-capture.sh frames pgn-120 --manual
```

Objetivo: ningún frame > 32 ms en el hilo de UI; progreso visible < 100 ms.

### S5 · Biblioteca con 200 elementos

Abrir la Biblioteca (con al menos 200 partidas/posiciones guardadas) y desplazar:

```sh
tools/perf-capture.sh frames biblioteca-200 --manual
```

Objetivo: sin lectura de disco en el hilo principal; primer frame < 200 ms;
scroll p95 ≤ 16,7 ms.

### S6 · Motor pensando con auditoría

En una partida contra el bot, capturar mientras el bot busca:

```sh
tools/perf-capture.sh frames bot-pensando --manual
```

Objetivo: p95 ≤ 16,7 ms.

## 4. Memoria

`gfxinfo` no mide memoria. Para PSS:

```sh
adb shell dumpsys meminfo mdv.chess.app | grep -E "TOTAL PSS|TOTAL RSS"
```

Repetir tras 10 vueltas completas a la cinta: el PSS debe quedar estable (sin
crecimiento monótono) y por debajo de 150 MB en el equipo de pruebas.

## 5. Interpretación

- Los picos aislados con `ui` bajo son esperas de vsync o de GPU, no trabajo de
  composición: no se arreglan optimizando Compose.
- Si `ui` sube durante un gesto, sospechar composición/medición (secciones
  pesadas, listas no perezosas).
- Si `ui` sube durante una animación, sospechar dibujo (tablero, decoración).
- Si hay jank justo tras un toque (guardar, importar, abrir biblioteca),
  sospechar I/O o cómputo en el hilo principal.
- Comparar siempre release contra release, mismo dispositivo y mismo escenario.

## 6. Métricas del compilador de Compose

Se activan por propiedad, sin dejar artefactos en el árbol:

```sh
./gradlew :app:compileDebugKotlin -Pmdv.compose.metrics=true --rerun
# salida: app/build/compose-metrics/ y app/build/compose-reports/
```

Línea base registrada el 2026-12-21 (debug): **407 composables, 237 saltables,
395 reiniciables**, 57 clases inestables inferidas, 96 argumentos inestables,
`StrongSkipping` e `IntrinsicRemember` activos. Sirve para comparar antes/después
de U4-U8; no sustituye la medición de frames en dispositivo.

## 7. Pendiente

- Probar el script en dispositivo y corregir lo que falle.
- Generar un Baseline Profile (en espera: sin dependencia nueva aprobada).
- Macrobenchmark con `androidx.benchmark` (en espera).
