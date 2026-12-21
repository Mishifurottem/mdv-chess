# QA del plan · La camada

**Revisor:** QA de plan (subagente independiente, solo lectura)
**Fecha:** 2026-12-21
**Veredicto:** APROBAR CON CAMBIOS

## Hallazgos y resolución

| # | Severidad | Hallazgo | Resolución adoptada |
|---|---|---|---|
| 1 | Alta | La fórmula 2/3 era ambigua y el teaser muere a las 15 partidas | Se fija `1 + 2·floorDiv(partidas, 3)` con tope en el roster. A las 15 se muestra “camada completa”. Tests: 0,1,2,3,4,6,14,15,99 y negativos |
| 2 | Alta | “1/11” confunde *ganado* con *presentado* | `CamadaRhythm` modela `earned` e `introduced` por separado. El prototipo arranca con `introduced = 1` por claridad visual; producción sigue en 0 hasta “Conocer” (cambiarlo requiere aprobación) |
| 3 | Alta | La rotación del rival no era estable dentro del ciclo | El conjunto de gatos se ancla al inicio del slot (`slot·4`); el índice rota por slot. Tests 3→4 y 7→8 con instantáneas distintas |
| 4 | Alta | Faltaba el gate de release | Se añade `:app:assembleRelease` a la verificación y se comprueba que el host debug no está en release |
| 5 | Media | Fallback de blur subespecificado y con riesgo de memoria | Bitmap a 96×96 (≈36 KB), una vez por gato+bucket, caché LRU de 8 (≈288 KB), reutilizando `LazyMediaCache`. Camino nativo aislado y gateado a API ≥ 31 |
| 6 | Media | Presupuesto de animación no medible | Máximos por tier: tarjetas animadas 1/2/4, ambientales 0/3/5, burst 6/8/12. Solo `graphicsLayer`. Medición de jank en release si hay dispositivo |
| 7 | Media | Lógica de ritmo duplicada | `CamadaRhythm` es parametrizable; un test cruzado comprueba que con 1 gato/ciclo coincide con `CatIntroDirector.metCount` |
| 8 | Media | Riesgo de privacidad en capturas | El prototipo usa un `PlayerSnapshot` sintético por defecto; nunca lee datos reales ni los imprime |
| 9 | Media | Afinidad sin fórmula y `ratePercent = 0` sin muestras | Neutro 0,5 sin oportunidades; fórmula acotada 0..1, sin NaN, determinista y de solo lectura |
| 10 | Media | Verificación de `@Preview` ambigua | Se declara: compila en debug; el render interactivo exige `ui-tooling` en el IDE. Los previews viven en `src/debug` para no viajar a release |
| 11 | Baja | Exceso documental | Se consolidan assets, decisiones y presupuesto en `ARCHITECTURE.md` |
| 12 | Baja | Falta el manifest del host debug | `src/debug/AndroidManifest.xml` con `exported="false"` explícito |
| 13 | Baja | Robustez del roster | `require(roster.isNotEmpty())` en las funciones públicas |

## Simplificaciones aceptadas

- Una sola pantalla de prototipo con controles, en vez de varias pantallas.
- Previews en un único archivo.
- Tests agrupados por sistema (ritmo, patrones, rendimiento, movimiento).

## Lo que no se simplifica

- La separación por capas conmutables: es el objetivo central del prototipo.
- El fallback de blur: es un requisito explícito del brief.
- La documentación de roles y track: es un requisito del usuario.
