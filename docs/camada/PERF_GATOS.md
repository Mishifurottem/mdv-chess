# Medición de rendimiento · pestaña Gatos (release)

**Estado:** pendiente de medición · el dispositivo no está conectado.

## Objetivo

Medir el coste real de las animaciones de **Biblioteca → Gatos** en un build
**release** (no debug), con el retrato vectorial integrado y el presupuesto por
tier activo.

## Entorno

| Elemento | Valor |
|---|---|
| Dispositivo | Z2464N (Android 15, API 36) — serial enmascarado `324651…` |
| Build | `assembleRelease` firmado con la clave de debug (misma firma, conserva datos) |
| Herramienta | `dumpsys gfxinfo` (+ `framestats`) |
| Fecha | 2026-12-22 |

## Protocolo

```sh
# 1. Instalar release (una vez firmado con la clave de debug)
adb install -r app-release-signed.apk

# 2. Abrir la app y navegar a Biblioteca → Gatos
adb shell am start -n mdv.chess.app/.MainActivity
# (esperar el boot botánico y tocar Biblioteca y Gatos)

# 3. Resetear contadores justo antes de medir
adb shell dumpsys gfxinfo mdv.chess.app reset

# 4. Dejar correr las animaciones ~10 s y hacer un scroll corto
sleep 10
adb shell input swipe 450 1500 450 1000 400
sleep 5

# 5. Capturar evidencia
adb shell dumpsys gfxinfo mdv.chess.app > gfxinfo-gatos.txt
adb shell dumpsys gfxinfo mdv.chess.app framestats > framestats-gatos.txt
```

## Métricas a registrar

- Frames totales y **Janky frames** (%).
- Percentiles p50 / p90 / p95 / p99 de frame time.
- Tiempo de UI y de dibujo (draw) p50/p95.
- Comparación contra una pantalla estática (Biblioteca → Partidas o la misma
  pestaña con movimiento reducido), si se puede obtener sin alterar ajustes del
  sistema.

## Resultados

_No medido todavía: el dispositivo estaba desconectado durante el turno._

## Criterio

- Sin jank sostenido: p95 de frame time ≤ 16,7 ms en el dispositivo de pruebas.
- Si hay jank, el siguiente paso es recortar partículas/eventos por tier, no la
  identidad del retrato (regla del brief).
