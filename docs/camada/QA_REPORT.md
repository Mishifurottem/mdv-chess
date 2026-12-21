# QA de implementación · La camada

**Revisor:** QA de implementación (subagente independiente, solo lectura)
**Fecha:** 2026-12-21
**Veredicto inicial:** APTO CON CAMBIOS (prototipo aislado, sin hallazgos altos)
**Veredicto final:** APTO tras aplicar las correcciones de abajo

## Hallazgos y resolución

| # | Sev. | Hallazgo | Resolución |
|---|---|---|---|
| 1 | Media | El rival dependía del `introduced` actual, así que cambiaba a mitad de slot | El pool se ancla a `earnedCount(anchor)`; se eliminó el parámetro `introduced`. Tests fijan `featured(4) = Chismoso`, `featured(8) = Noctis` y estabilidad 4→7 |
| 2 | Media | `complete` se mostraba como “los 11 gatos te acompañan” con gatos pendientes | Se añadió `CamadaProgress.allIntroduced = complete && pending == 0`; la UI usa ese valor. Test con `progress(15, 1)` |
| 3 | Media | `reducedMotion` manual no respetaba el ajuste del sistema; con él seguían dibujándose partículas | `effectiveReducedMotion = switch ∨ ANIMATOR_DURATION_SCALE ≤ 0 ∨ LocalInspectionMode`. La tarjeta quita `AMBIENT`/`BURST` en movimiento reducido. El bucle de parpadeo sale por el flag efectivo |
| 4 | Media | El teaser asumía 3 partidas por ciclo | `CamadaConfig` se pasa a la pantalla, al progreso, al subtítulo y al teaser |
| 5 | Baja | `Rect(...)` por frame en el recorte del bloom | El arreglo sugerido (`addOval(left, top, right, bottom)`) no existe en Compose 1.7: se implementó un círculo con 4 cúbicas sobre un `Path` memorizado, sin allocaciones |
| 6 | Baja | El gato que llega se dibujaba en el héroe y otra vez como sellado | La grilla excluye el índice en presentación cuando hay pendientes |
| 7 | Baja | “Conocer · quedan 0” con un solo pendiente | El botón dice “Conocer” cuando queda uno |
| 8 | Baja | Semántica sin rol; textos de 9-10 sp con acento al 85 % | Textos a 10 sp, motivo en `onSurfaceVariant` y “RIVAL” en `primary`. `role` no está disponible como propiedad semántica en esta versión de Compose; la descripción de contenido cubre la tarjeta |
| 9 | Baja | Previews de pantalla completa con animación infinita | `LocalInspectionMode` fuerza movimiento reducido en la pantalla; los previews de tarjeta ya usan `animate = false` |

## Tests añadidos o reforzados

- Ritmo: fórmula en 0/1/2/3/4/6/14/15/99, `Int.MAX_VALUE`, config alternativa (2 por 5), config inválida, negativos, roster de 1, roster vacío.
- Progreso: `introduced` negativo, recorte a `earned`, límite exacto del ciclo, `complete` vs `allIntroduced`.
- Rival: periodo de 4 fijado (0≡3, 4≠3), estabilidad 4→7 y 8→11, nunca fuera de los ganados.
- Patrones: amenazas sin muestras no penalizan; mala respuesta favorece la empatía; determinismo y no mutación.
- Rendimiento/movimiento: matriz de blur (API < 31 nunca nativo; LOW+lowRam → velo), monotonía del bucket, negativos, `preblurSidePx` acotado, entradas inválidas, doble parpadeo con distribución no trivial.
- Se eliminaron aserciones tautológicas (comparar una función consigo misma).

## Evidencia final

| Comprobación | Resultado |
|---|---|
| `:app:testDebugUnitTest` | **326 tests, 0 fallos, 1 saltado** (match de Elo) |
| Tests de la camada | **38**, todos en verde |
| `:app:assembleRelease` | BUILD SUCCESSFUL |
| APK release | 9.775.688 bytes (sin R8), sin `INTERNET` |
| Dex release | Sin `CamadaPrototypeActivity` ni `CamadaPreviews` |
| Dispositivo (Z2464N, Android 15) | Verificado con blur nativo (tier HIGH) y fallback preblureado (tier LOW, API simulada 26) |

## No verificado

- Un dispositivo real con API 26: la selección de camino se simuló por override en hardware API 36; el dibujo preblureado sí se ejecutó en el dispositivo, pero no bajo un runtime antiguo.
- Jank con `gfxinfo` en release y contraste medido con herramienta.
- TalkBack y fuente grande en dispositivo: hay previews y semántica, no prueba manual.
- El render interactivo de `@Preview` en Android Studio: los previews compilan; hace falta `ui-tooling` en el IDE.

## Riesgo residual

Bajo en memoria y peso (sin assets nuevos, un bitmap ≤ 36 KB por tarjeta). Medio en integración: conectar el sistema a producción cambiaría el ritmo 1/3 → 2/3 y el rival adaptativo por rotación de roster, decisiones de producto pendientes.
