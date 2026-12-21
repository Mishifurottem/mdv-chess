# QA de plan · Caracterización viva

**Estado:** APROBAR CON CAMBIOS
**Revisores:** QA de plan (subagente independiente) + QA de implementación (subagente independiente) + Orquestador
**Fecha:** 2026-12-21
**Plan revisado:** `PLAN_CARACTER.md` (commit `11c7035`), base `BRIEF_CARACTER.md` v0.1

## Decisiones del Product Owner

- Producción mantiene el ritmo **1/3**.
- Sin integración a `CatsSection` en esta fase.
- No se repone el host debug.
- El prototipo aislado puede seguir mostrando 2/3 como demo del objetivo del brief.

## 1. Fase 0 obligatoria: correcciones base

La auditoría independiente del código encontró defectos que hoy afectan a todas las
tarjetas. Verificados por el Orquestador en el código. Antes de añadir caracterización:

| # | Sev | Archivo | Corrección |
|---|---|---|---|
| 1 | Media | `logic/CamadaSystems.kt:159` | `preblurSidePx` está invertido: el bitmap es más grande con más blur. Invertir el mapeo y corregir `CamadaSystemsTest.kt:112` (el lado debe decrecer al aumentar el bucket). |
| 2 | Media | `render/CatPortrait.kt:162` | Escala no uniforme: el retrato se estira en todas las tarjetas. Usar `s = min(width, height) / 100f` centrado, o forzar `aspectRatio` y letterbox. |
| 3 | Media | `render/CamadaPrototypeScreen.kt:244,287` | El presupuesto de tarjetas animadas no incluye héroe ni teaser (LOW anima 2, HIGH hasta 5). Contador único para todas las tarjetas y pausa por visibilidad. |
| 4 | Baja | `render/CamadaCards.kt:129` | Estado de animación heredado al cambiar de gato en el héroe. `remember(revealKey)` y `eyeOpen.snapTo(1f)` al iniciar el parpadeo. |
| 5 | Baja | `render/CamadaPrototypeScreen.kt:200` | El texto de progreso tapa las presentaciones pendientes: comprobar `pending > 0` antes que `gamesToNextUnlock`. |
| 6 | Baja | `logic/CamadaSystems.kt:138` | `staggerDelayMs` desborda con índices grandes: acotar antes de multiplicar o usar `Long`; test con `Int.MAX_VALUE`. |
| 7 | Baja | `render/CamadaPrototypeScreen.kt:148` | El contador de partidas del prototipo puede volverse negativo: tope explícito. |
| 8 | Baja | `render/CatPortrait.kt:187` + teaser | El teaser dibuja la silueta con tinta 86–92 % en vez del 22 % documentado: parametrizar el alpha por estado. |
| 9 | Baja | `render/CamadaPrototypeScreen.kt:211` | “Rival actual” muestra el nombre de un gato sellado: “???” si el rival no está presentado. |
| 10 | Baja | `logic/CamadaPatternLink.kt:72` | Rama muerta por guard duplicado: eliminar la condición repetida o mover el caso neutro fuera. |

Evidencia requerida: build + suite y un test nuevo por corrección cuando aplique.

## 2. Cambios requeridos al plan de caracterización

1. **Motor de comportamientos con reglas de composición.** Prioridad
   `reveal > reacción > micro-evento (máx. 1) > idle`; semilla
   `hash(catId, partIndex, eventIndex)`; envolvente attack/hold/release y mezcla
   explícitas; test de que dos eventos no tocan la misma parte a la vez. Fusionar
   `saccade` dentro de los ojos si no tiene consumidor propio.
2. **Timeline canónico del reveal.** Tabla ordenada por inicio, con solape
   explícito y partes afectadas; declarar “sustituye `DESIGN.md` §4”; beat de
   anticipación 80–120 ms antes del pop; verificación con un preview estático
   nombrado en el punto medio de cada beat.
3. **Eventos v1 limitados al rig real.** Oreja, tilt/asentir, slow blink,
   coletazo y amasado. Bostezo, lamido y estiramiento pasan a P1 con rig de boca y
   patas. Cada gato con pool de ≥ 3 eventos de peso > 0.
4. **Personalidad como datos acotados.** Máximo 4 arquetipos paramétricos en v1
   asignados a los 11 gatos; la tabla de 11 se permite si reusa esos 4 perfiles.
   Tests de invariantes (sin NaN, mismos pesos para el mismo `catId`).
5. **Presupuesto medible.** Extender la tabla por tier: tarjetas animadas (1/2/4),
   eventos concurrentes (0/1/1), transforms máximos por tarjeta y capas de
   profundidad, además de ambientales/burst/blur. Test puro del presupuesto y
   criterio de jank en release con `gfxinfo` (o declararlo no medido).
6. **Gates de aceptación ejecutables.** `:app:assembleDebug` +
   `:app:testDebugUnitTest`; `:app:assembleRelease`; suite completa;
   `git diff --stat` vacío en archivos de producción; test de movimiento reducido
   (todos los drivers a 0); API 26 probada o declarada no hecha; scrubber solo en
   pantalla; sin toggle antes/después permanente.
7. **“LOW sigue vivo”.** Se cuenta como comportamiento activo
   respiración + cola + parpadeo; los micro-eventos quedan apagados. Documentarlo
   así para que el criterio sea verificable.

## 3. Respuestas a las preguntas del plan

1. El prototipo sigue en 2/3 como demo; producción queda en 1/3.
2. Sí: el teaser respira en la pose; el radio de blur solo se cuantiza en `NATIVE`
   si se mide que es barato.
3. Patas y amasado: P1, no v1.
4. La comparativa basta como previews; sin toggle de pantalla.
5. Sin host debug, la evidencia es previews compiladas + tests JVM + build; la
   verificación en dispositivo se declara no hecha.

## 4. Gate

El plan revisado (v2) vuelve a QA antes de escribir código de caracterización.
La Fase 0 de correcciones base queda autorizada en cuanto se registre.
