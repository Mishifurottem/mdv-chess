---
name: Motor MDV
description: Flujo medido para mejorar el motor propio de ajedrez (MdvSearch, Rusha, híbrido). Usar al tocar búsqueda, evaluación, poda, rendimiento o fuerza de juego.
---

# Motor MDV: flujo de mejora

## Dónde está el código

- Motor y búsqueda: `app/src/main/java/mdv/chess/app/engine/`
  (`MdvSearch.kt`, `ChessEngine.kt`, `UciProtocol.kt`, `hybrid/`).
- Núcleo de reglas empaquetado: `app/libs/mdv-chess-core.jar` (sin fuente en el repo).
- Tests: `app/src/test/java/mdv/chess/app/engine/`, `.../engine/hybrid/` y `.../core/`.

## Regla de oro

Nunca optimices sin medir. Un cambio → una medición → una decisión.
Si no mejora de forma reproducible, se revierte. No encadenes cambios.

## 1. Línea base (siempre antes de tocar nada)

```bash
export JAVA_HOME=~/android-dev/toolchain/jdk-21.0.13.1+2
sh tools/core-check.sh
./gradlew :app:testDebugUnitTest --tests "mdv.chess.app.core.*" --tests "mdv.chess.app.engine.*"
```

- Aquí las tareas Gradle van de una en una (RAM limitada).
- Anota el estado: tests en verde/rojo, tiempo total, y nodos/segundo si el test los imprime.

## 2. Corrección primero (perft)

- Perft es el candado: posiciones estándar (inicial, Kiwipete, posición 3/4/5) deben dar los conteos exactos.
- Si un cambio altera un conteo de perft, es un bug de reglas: se corrige antes de seguir.
- Nunca "arregles" un test de perft cambiando el valor esperado.

## 3. Medición de rendimiento

Sin dependencias nuevas (JVM estándar basta):

- Mide con un test JUnit temporal, p. ej. la misma posición a profundidad fija N veces, e imprime ms y nodos.
- Fija siempre la misma entrada: FEN, profundidad/tiempo, hash, hilos = 1.
- Repite al menos 5 veces y descarta el primer resultado (calentamiento del JIT).
- Para perfilado, JFR viene con el JDK; puedes adjuntarlo al worker de test con
  `jcmd <pid> JFR.start` y luego `jfr print --events jdk.ExecutionSample <archivo>`.
- Sospechosos típicos en Kotlin/JVM: allocaciones en bucles calientes, listas/objetos por jugada,
  ordenación innecesaria, copias de tablero. Prefiere arrays primitivos y reutilizar buffers.

## 4. Medición de fuerza

- Partidas con control de tiempo fijo, posiciones iniciales variadas y colores alternados.
- Menos de 50 partidas es ruido: con 20 partidas el margen ronda ±100 Elo; con 100, ±50.
- Registra W/D/L y el Elo estimado; no declares mejora por una racha corta.

## 5. Registro obligatorio

Añade una fila a `docs/engine-log.md` por cada experimento (aunque sea negativo):

```md
| 2026-12-20 | poda por aspiration window | 850 kn/s | 920 kn/s, 14W-5D-1L | adoptado |
```

## 6. Guardarraíles

- No añadir librerías al runtime de la app (peso del APK). Herramientas externas solo en desarrollo.
- No copiar código GPL/AGPL al proyecto (Stockfish, lc0, python-chess, chessground...). Como herramienta local de comparación no empaquetada sí se pueden usar.
- Mantener en verde `UciProtocolTest` y `UciEngineClientTest`: el protocolo es contrato.
- Ejecutar la suite completa antes de dar por terminado y decir si no se probó en dispositivo.
