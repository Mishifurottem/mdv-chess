# QA de implementación · Caracterización viva

**Revisor:** QA de implementación (subagente independiente, solo lectura)
**Fecha:** 2026-12-21
**Veredicto del revisor:** APTO CON CAMBIOS
**Veredicto tras correcciones:** APTO (los medios corregidos; los límites externos se declaran)

## Hallazgos y resolución

| # | Sev. | Hallazgo | Resolución |
|---|---|---|---|
| 1 | Media | `popScale` se aplicaba con movimiento reducido | `popScale(timeMs, reducedMotion)` devuelve 1; test |
| 2 | Media | Los eventos del rig no se suprimían con movimiento reducido si había tiempo externo | `suppressed = bloom < 1f \|\| reducedMotion`; los drivers ya devuelven 0 |
| 3 | Media | Suma ciega de idle + evento en oreja, cabeza y cola | `CamadaBehavior.blend(idle, pose, peso)` usado en las cuatro partes; test |
| 4 | Media | Solo se consumían BLOOM, CHROME y POP del timeline | Ahora: PRESENCE → alpha; INK → rim; BLOOM → color; ANTICIPATION → squash; CHROME → texto; POP → escala; LIFE → coletazo; `eyeColor` → tono del iris |
| 5 | Baja | Caché del preblur sin el tier | Clave `budget.tier` |
| 6 | Baja | Reloj de 120 s con salto al reiniciar | 10 min de reloj y comportamiento en módulo de 120 s; el salto al reiniciar queda documentado |
| 7 | Baja | `Settings.Global` en composición sin guarda | `runCatching` + salto en `LocalInspectionMode` |
| 8 | Baja | Claves Compose incompletas | `revealKey = replay·100 + índice`; `staggerIndex` en `LaunchedEffect` |
| 9 | Baja | Horizonte y buckets sin tope | `MAX_HORIZON_MS = 600 s`; `buckets` validado en 1..64 |
| 10 | Baja | Faltaban previews reducidos de 64/112/completa y de modos de blur | Añadidos |
| 11 | Baja | El path count era una constante manual | `FixedPathNames` como manifiesto; el conteo se deriva de la lista y se testea |

## Tests añadidos

- `popScale` con movimiento reducido.
- Horizonte `Long.MAX_VALUE` acotado y `evaluate` con tiempo extremo.
- Mezcla explícita `blend` (pesos 0, 1, 0,5 y fuera de rango).
- Tiempo negativo y extremo en drivers; semillas 0, negativa e `Int.MIN_VALUE`.
- `preblurSidePx` con `buckets` 0 y 65 (excepción).
- Las 4 posturas distintas; fronteras de detalle 80/200 dp.
- Roster vacío en `progress` y `featured` (excepción esperada).
- Manifiesto de paths (12 únicos) y presupuesto ≤ 40.

## Evidencia final

| Comprobación | Resultado |
|---|---|
| `:app:assembleDebug` | en verde |
| `:app:assembleRelease` | en verde |
| Suite completa | **392 tests, 0 fallos, 1 saltado** (match de Elo) |
| APK release | ≈ 9,8 MB, sin `INTERNET` |
| Dex release | sin `CamadaPrototypeActivity` ni `CamadaPreviews` |
| Producción | sin cambios en `CatsSection`, `CatIntroDirector`, `CatRival`, Room ni `cats_manifest.json` |
| Dependencias / assets | sin cambios |

## No hecho (se declara, no se finge)

- **API 26 real:** no hay dispositivo con esa versión. La matriz de decisión está testeada y el camino preblureado se ejecutó en hardware API 36 con tier bajo simulado.
- **Verificación en dispositivo de esta fase:** no hay host debug en el manifiesto (por decisión del Product Owner). Queda la verificación previa de las tarjetas base y los previews compilados.
- **Jank con `gfxinfo`:** no medido.
- **Contraste con herramienta y TalkBack:** no medidos; la semántica y el movimiento reducido están cubiertos por diseño y tests.

## Riesgo residual

Medio si se integra a producción sin re-QA de rendimiento y accesibilidad: clips anidados en gama baja, calidad del retrato a 64 dp y empalme del reloj de 10 min. Bajo en memoria, peso y privacidad.
