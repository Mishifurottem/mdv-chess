---
description: Itera el motor con medición, perft y registro
---

Objetivo: $ARGUMENTS

Carga la skill `engine-dev` y síguela al pie de la letra:

1. Lee el código relevante (`app/src/main/java/mdv/chess/app/engine/`) y sus tests.
2. Establece la línea base: `sh tools/core-check.sh` y los tests de motor (una tarea Gradle a la vez).
3. Propón el cambio más pequeño que pueda mejorar el objetivo.
4. Mide igual que la base; decide adoptar o revertir.
5. Registra el experimento en `docs/engine-log.md`.
6. Deja el árbol en verde y resume qué cambió y con qué evidencia.

Si el objetivo está vacío, pide que se especifique (fuerza, velocidad, táctica, finales, híbrido…).
