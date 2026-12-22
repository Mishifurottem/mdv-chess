# Track de actividades · La camada

Regla: cada entrada registra **rol, plan, resultado y evidencia**. Los datos
sensibles se enmascaran (`<WORKSPACE>`, serial `324651…`, credenciales nunca).

## 2026-12-21

### F0 · Contexto (Orquestador)
- **Plan:** leer instrucciones del repo, lecciones, árbol de código, subsistema de gatos, capturas y licencias.
- **Hecho:** leídos `AGENTS.md`, `docs/agent-lessons.md`, `AGENT_CONTEXT.md`, `MDV_CHESS_COMPLETO.md`, `CatModels`, `CatIntroDirector`, `CatPatternAdapter`, `CatRival`, `CatEventDirector`, `CatStateRepository`, `EmotionEngine`, `CatsSection`, `LibrarySection`, `LearningCore`, `PlayerPatterns`, `Theme` y `GlobalTheme`.
- **Evidencia:** el roster tiene 11 gatos; `metCount(0) == 1` (Hyper); el ritmo actual es 1/3 y la rotación 4; `cats_manifest.json` no tiene imágenes; las 11 fotos de WhatsApp están `BLOCKED`.
- **Captura actual:** se navegó por ADB a Biblioteca → Gatos y se capturó la pantalla (fuera del repo, `/tmp/opencode`). Muestra “La camada”, 1/11, Hyper “Emocionado · RIVAL ACTUAL”, teaser “???” y Auditoría.

### F1 · Roles y plan (Orquestador)
- **Plan:** definir roles, escribir `PLAN.md` y `DESIGN.md`, delegar la revisión a QA antes de codificar.
- **Hecho:** `ROLES.md`, `PLAN.md`, `DESIGN.md`.
- **Decisión:** no se crea un repo nuevo: ya existe uno local en la rama `feat/ecosystem-v4`; se commitea por unidad sin push y sin tocar los cambios ajenos sin commitear.

### F1 · QA de plan (QA de plan · subagente)
- **Plan:** revisar alcance, simplicidad, riesgos, criterios y licencias en solo lectura.
- **Resultado:** APROBAR CON CAMBIOS. Hallazgos altos: fórmula 2/3 ambigua, `earned` vs `introduced`, estabilidad de rotación y falta de gate de release.
- **Resolución:** ver `QA_PLAN_REVIEW.md`. Se adoptó fórmula única, separación de contadores, rotación anclada al slot, `assembleRelease` en criterios, presupuesto de partículas y caché de blur acotada.

### F2 · Núcleo puro (Ingeniería Compose + QA)
- **Plan:** implementar modelo, ritmo, puente de patrones, rendimiento y movimiento determinista; escribir tests antes de la UI.
- **Hecho:** `CamadaModels.kt`, `CamadaRhythm.kt`, `CamadaPatternLink.kt`, `CamadaSystems.kt` y 3 suites.
- **Evidencia:** 30 tests en verde (`:app:testDebugUnitTest --tests "mdv.chess.app.ui.cats.logic.*"`).
- **Corrección:** un test esperaba mal el bucket de blur; se detectó que `coerceIn` no era la semántica correcta y se cambió a `floorMod`.

### F3–F4 · Retrato y animaciones (Ingeniería Compose)
- **Plan:** canvas único por tarjeta, capas conmutables, estado de animación leído solo en dibujo.
- **Hecho:** `CatPortrait.kt` (paletas, paths 100×100, dibujo), `CamadaCards.kt` (reveal spring, respiración, parpadeo, partículas, teaser, blur nativo/preblureado/velo).
- **Evidencia:** `:app:compileDebugKotlin` y `:app:assembleDebug` en verde.

### F5 · Pantalla, previews y host (Ingeniería Compose)
- **Plan:** pantalla autocontenida con controles; previews en debug; host de dispositivo solo debug.
- **Hecho:** `CamadaPrototypeScreen.kt`, `CamadaPreviews.kt`, host debug con extras `games/introduced/tier/sdk/reduced`.
- **Evidencia en dispositivo:** capturas con blur nativo (API 36, tier HIGH) y con fallback preblureado (tier LOW, API 26 simulada, `ambiental=0 · burst=6 · tarjetas animadas=1`).

### F5 · Corrección de regresión (QA + Orquestador)
- **Síntoma:** `PrivacyManifestTest` falló: esperaba solo `MainActivity` y el host debug añadía `CamadaPrototypeActivity` al manifiesto fusionado.
- **Causa:** el host se declaró en `src/debug/AndroidManifest.xml`; el test audita el manifiesto debug real.
- **Corrección:** se retiró el host después de usarlo (el prototipo queda en previews). No se modificó el test de privacidad. Snippet para reponerlo: `<activity android:name=".CamadaPrototypeActivity" android:exported="true"/>` en `src/debug/AndroidManifest.xml` y `adb shell am start -n mdv.chess.app/.CamadaPrototypeActivity --ei tier 1 --ei sdk 26 --ez reduced true`.
- **Estado:** re-verificado en el dispositivo con los ajustes finales (16:14) y retirado de nuevo; suite completa en verde.

### F6 · QA de implementación (QA de implementación · subagente)
- **Plan:** revisar corrección, Compose, memoria, API 26, accesibilidad, privacidad, tests e integración.
- **Resultado:** APTO CON CAMBIOS, sin hallazgos altos. Ver `QA_REPORT.md`.
- **Correcciones aplicadas:** rival estable por slot, `allIntroduced`, movimiento reducido del sistema, `CamadaConfig` en el teaser, círculo sin `Rect`, grilla sin duplicado, textos de 10 sp, previews estáticos y tests adicionales.
- **Evidencia:** 38 tests de la camada; suite completa 326 tests, 0 fallos, 1 saltado; `assembleRelease` en verde.

### F7 · Cierre
- **Documentación:** `README`, `PLAN`, `ROLES`, `DESIGN`, `ARCHITECTURE`, `QA_PLAN_REVIEW`, `QA_REPORT`, `LESSONS`.
- **Commits por unidad:** docs de la camada; lógica + tests; render + previews.
- **Producción intacta:** sin cambios en `CatsSection`, navegación, Room ni `cats_manifest.json`.

### F8 · Mejora de calidad creativa (Orquestador)
- **Plan:** diagnosticar la camada como “retrato que se mueve” y redactar un brief de caracterización viva (rig, drivers, comportamientos, personalidad, presupuesto).
- **Hecho:** `BRIEF_CARACTER.md` v0.1. Se delega el plan de implementación a la sesión del prototipo; QA revisa el plan antes de codificar.
- **Decisión del Product Owner:** producción sigue con ritmo 1/3; sin integración a `CatsSection` por ahora; no se repone el host debug.

### F9 · Plan de caracterización viva (Ingeniería Compose + Diseño)
- **Plan:** leer el brief, contrastarlo con el prototipo actual y escribir un plan por fases sin tocar código.
- **Hecho:** `PLAN_CARACTER.md`: rig, drivers, motor de comportamientos, personalidad, beats de reveal, teaser, partículas, gating por tier, tests, previews, riesgos, commits y criterios de aceptación.
- **Postura crítica:** se difieren patas/amasado, la comparativa se limita a previews, el blur del teaser no se anima por frame y la profundidad se parte por tier.
- **Decisión explícita:** sin host debug no hay verificación en dispositivo en esta fase; se verifica con tests JVM y compilación de previews.
- **Estado:** pendiente de QA de plan.

### F10 · QA del plan de caracterización (Orquestador + QA)
- **Plan:** revisar el brief y el plan con dos QA independientes (plan e implementación) y consolidar.
- **Resultado:** APROBAR CON CAMBIOS. Fase 0 autorizada para corregir 3 defectos medios y 7 bajos del prototipo; el plan de caracterización se recorta y se revisa de nuevo antes de codificar.
- **Evidencia:** `QA_PLAN_CARACTER.md`.

### F10 · Fase 0: correcciones base autorizadas por QA

#### F10.1 · Lógica determinista del presupuesto y enlaces (Ingeniería Compose)
- **Plan:** corregir el mapeo invertido de `preblurSidePx`, el desborde de `staggerDelayMs` y la rama muerta de `CamadaPatternLink`; actualizar los tests afectados.
- **Hecho:** el bucket alto ahora produce un bitmap más pequeño (más blur); el stagger usa `Long` y se corta en 350 ms también con `Int.MAX_VALUE`; se eliminó la condición imposible `opportunities == 0` dentro de un guard `> 0`.
- **Evidencia:** tests de la camada en verde; suite completa 330 tests, 0 fallos, 1 saltado; `assembleDebug` y `assembleRelease` en verde.

#### F10.2 · Retrato uniforme y estado de animación acotado (Ingeniería Compose)
- **Plan:** escalar el retrato con el lado menor y letterbox; reiniciar los `Animatable` cuando cambia `revealKey`; resetear el ojo al arrancar el parpadeo; parametrizar la tinta de la silueta por estado.
- **Hecho:** geometría pura movida a `CatPortraitGeometry.kt` (testeable sin Android); teaser al 24 % de tinta; héroe sin estado heredado del gato anterior.
- **Evidencia:** `CatPortraitGeometryTest` en verde; suite completa 330 tests, 0 fallos, 1 saltado; debug y release en verde.

#### F10.3 · Presupuesto único de animación y textos del prototipo (Ingeniería Compose)
- **Plan:** un solo contador de tarjetas animadas para héroe, grilla y teaser; `LazyColumn` para liberar lo que sale de pantalla; priorizar pendientes en el resumen; ocultar el nombre del rival no presentado; acotar los contadores de la demo.
- **Hecho:** `animatedIds` único en orden de aparición; lista perezosa; “Rival actual: ???” si está sellado; partidas acotadas a 0..999.
- **Evidencia:** `assembleDebug` en verde; suite completa 330 tests, 0 fallos, 1 saltado; `assembleRelease` en verde.

#### F10.4 · Plan de caracterización v2 tras QA (Ingeniería Compose + Diseño)
- **Plan:** incorporar el bloque §2 de `QA_PLAN_CARACTER.md` y responder sus 5 preguntas (§3) sin escribir código de caracterización.
- **Hecho:** composición por prioridad con máx. 1 micro-evento y semilla por parte; timeline canónico que sustituye `DESIGN.md` §4; 4 eventos v1 limitados al rig real; 4 arquetipos paramétricos; presupuesto medible; gates ejecutables; “LOW sigue vivo” definido como respiración + cola + parpadeo.
- **Postura:** bostezo, lamido, estiramiento y amasado pasan a P1; la comparativa queda solo en previews; sin host debug la verificación en dispositivo se declara no hecha.
- **Evidencia:** `PLAN_CARACTER.md` v2; `DESIGN.md` §4 marcado como sustituido.

### F11 · Retrato v2 y correcciones del plan (Ingeniería Compose + Diseño)
- **Plan:** leer `BRIEF_RETRATO_V2.md`; ordenar el timeline por inicio y los tiempos de preview; ampliar el plan con la fase de retrato.
- **Hecho:** tabla del timeline ordenada; previews ordenados (`75, 275, 525, 645, 750, 760, 1000`); nueva sección “Fase Retrato v2” con anatomía, pelaje por capas, marcas, ojos, posturas, gates 64/112/pantalla completa, ≤ 40 paths, 0 bitmaps y tests.
- **Decisiones:** 8 primitivas de marca parametrizadas en vez de 11 geometrías; parallax solo en HIGH; `PortraitDetail` por tamaño, no por tier (LOW conserva la identidad).
- **Restricción:** sin Gradle (otra sesión compilando, RAM escasa) y sin código de caracterización ni de retrato.
- **Estado:** plan v3 pendiente de QA.

### F12 · Caracterización autorizada

#### F12.1 · Personalidad y drivers (Ingeniería Compose)
- **Plan:** 4 arquetipos paramétricos, asignación de los 11 gatos y drivers puros (respiración asimétrica, parpadeo, sacada, cola, orejas, ánimo) con movimiento reducido a cero.
- **Hecho:** `CamadaCharacterModels.kt`, `CatPersonality.kt`, `CamadaDrivers.kt`.
- **Evidencia:** `assembleDebug` en verde; `CatPersonalityTest` y `CamadaDriversTest` en verde; suite completa 348 tests, 0 fallos, 1 saltado.
- **Corrección:** el perfil `SLEEPY` tenía tempo fuera de rango (0,75 / 0,65 / 0,7) y rompía la inicialización del objeto; se ajustó a los límites 0,8 / 0,7 / 0,8.

#### F12.2 · Motor de comportamientos (Ingeniería Compose)
- **Plan:** 4 eventos v1 con peso por personalidad y ánimo, plan determinista, máximo un evento, envolvente attack/hold/release, gating por tier y prioridad `reveal > reacción > evento > idle`.
- **Hecho:** `CamadaBehavior.kt` con `BehaviorEvent`, `CamadaBehaviorPlan`, scheduler, `evaluate` sobre buffer reutilizado, `idleWeight` y `winner`.
- **Evidencia:** `CamadaBehaviorTest` en verde; `assembleDebug` en verde; suite completa 362 tests, 0 fallos, 1 saltado.

#### F12.3 · Timeline canónico del reveal (Diseño + Ingeniería Compose)
- **Plan:** ventanas ordenadas por inicio con solapes declarados, anticipación 80–120 ms antes del pop, pop con squash/stretch y movimiento reducido sin oscilación.
- **Hecho:** `CamadaRevealTimeline.kt`; sustituye `DESIGN.md` §4.
- **Evidencia:** `CamadaRevealTimelineTest` en verde; `assembleDebug` en verde; suite completa 370 tests, 0 fallos, 1 saltado.

#### F12.4 · Rig articulado y retrato habitado (Ingeniería Compose)
- **Plan:** separar orejas, añadir cola en cadena, transformar cabeza, ojos, bigotes y cuerpo, y conectar drivers, comportamientos y timeline dentro del `Canvas`.
- **Hecho:** `CatRigMath.kt`; `CatPortrait.kt` con 6 partes articuladas; `CamadaCards.kt` con un solo reloj, plan de comportamientos y reveal por beats.
- **Decisión:** el trazo de tinta usa rim fade (el fallback previsto en el plan) en vez de `PathMeasure`, para no arriesgar sin verificación en dispositivo.
- **Evidencia:** `CatRigMathTest` y suites de la camada en verde; `assembleDebug` en verde; suite completa 376 tests, 0 fallos, 1 saltado.

#### F12.5 · Teaser vivo y partículas con intención (Ingeniería Compose)
- **Plan:** familias de partícula (polvo, luciérnaga, chispa, pétalo), profundidad, grano de papel, hojas con parallax y fuga de color en el teaser.
- **Hecho:** `ParticleKind` y `depth` en el modelo; specs por tier; dibujo por familia; `colorLeak` en la silueta; backdrop con grano en MID y hojas en HIGH.
- **Decisión:** el radio de blur no se anima por frame; respira la pose y la fuga de color.
- **Evidencia:** suites de la camada en verde; `assembleDebug` en verde; suite completa 377 tests, 0 fallos, 1 saltado.

#### F12.6 · Previews de carácter y retrato (Ingeniería Compose)
- **Plan:** scrubber temporal, un preview nombrado por beat en su punto medio, 4 arquetipos, tiers, movimiento reducido, teaser, inspector de capas, 64/112/pantalla completa, comparativa LOW/HIGH e inspector de comportamiento.
- **Hecho:** `CamadaPreviews.kt` ampliado; todos los previews usan tiempo fijo y `animate = false` para no correr loops infinitos.
- **Evidencia:** `assembleDebug` en verde; suite completa 377 tests, 0 fallos, 1 saltado.

#### F12.7 · Retrato v2 (Diseño + Ingeniería Compose)
- **Plan:** anatomía por capas, pelaje de tres valores, 8 primitivas de marca parametrizadas, ojos de dos tonos con párpado, posturas por arquetipo y detalle por tamaño; ≤ 40 paths y 0 bitmaps.
- **Hecho:** `CatPortraitSpec.kt`; paleta extraída a `CatPalette.kt`; retrato con sombreado, marcas por spec, ojos de 3 estados y gates 64/112/pantalla completa; flag `portraitV2Enabled` para la comparativa.
- **Decisión:** `PortraitDetail` se deriva del tamaño, nunca del tier: LOW conserva la identidad del gato.
- **Evidencia:** `CatPortraitSpecTest` y suites de la camada en verde; `assembleDebug` en verde; suite completa 384 tests, 0 fallos, 1 saltado.

### F13 · Verificación final de la caracterización (QA + Orquestador)
- **Plan:** correr `assembleDebug`, `assembleRelease` y la suite completa de una vez (una sola invocación de Gradle), y revisar el APK release.
- **Evidencia:** 384 tests, 0 fallos, 1 saltado (Elo); APK release de 9.824.840 bytes sin `INTERNET`, sin `CamadaPrototypeActivity` ni `CamadaPreviews`.
- **Producción intacta:** sin cambios en `CatsSection`, `CatIntroDirector`, `CatRival`, Room ni `cats_manifest.json`; sin dependencias ni assets nuevos.
- **No hecho (se declara):** API 26 real, verificación en dispositivo de esta fase (no hay host debug), jank medido con `gfxinfo` y contraste medido con herramienta. Movimiento reducido sí está cubierto por test.
- **Estado:** pendiente el QA independiente de implementación y el cierre documental.

### F14 · Cierre de QA de la caracterización (QA + Orquestador)
- **Plan:** revisar el informe del QA independiente y corregir los hallazgos medios y los bajos baratos antes de cerrar.
- **Hecho:** movimiento reducido respetado en pop y eventos; mezcla explícita `idle/pose` por peso; los 7 beats del timeline con consumidor; claves Compose por gato; topes de horizonte y buckets; guarda de `Settings.Global`; previews reducidos en 64/112/completa y de los 3 modos de blur.
- **Evidencia:** `assembleDebug` + `assembleRelease` + suite completa → **392 tests, 0 fallos, 1 saltado**; APK release 9.824.840 bytes sin `INTERNET` ni componentes/previews debug.
- **No hecho (declarado):** API 26 real, verificación en dispositivo de esta fase, jank con `gfxinfo` y contraste medido. Movimiento reducido y semántica están cubiertos por tests y diseño.
- **Riesgo residual:** medio en rendimiento/calidad visual si se integra sin re-QA en gama baja; bajo en memoria, peso y privacidad.

### F15 · Entrega 1: retrato vectorial en la pestaña Gatos (Producción)
- **Plan:** sustituir el dibujo rectangular de `CatsSection` por el retrato vectorial de `ui/cats`, conservando layout, textos, estados y comportamiento; sin tocar ritmo, directores, Room ni assets.
- **Hecho:** host reutilizable `CamadaPortrait` (reloj solo si la tarjeta está visible y el tier lo permite, plan por gato y movimiento reducido del sistema); `CamadaVisibility` puro con tests; `CatsSection` usa el retrato en la tarjeta y en la llegada.
- **Presupuesto:** `rememberCamadaBudget()` decide cuántas tarjetas animan (1/2/4 por tier); el resto conserva el retrato estático.
- **Evidencia:** `assembleDebug` en verde; suites de la camada en verde; suite completa 394 tests, 0 fallos, 1 saltado.
- **No hecho (declarado):** verificación en dispositivo (el teléfono está desconectado) y API 26.

## Turno nocturno 2026-12-21/22

### F16.1 · Room fuera de la composición (Ingeniería Compose)
- **Plan:** abrir `LocalData.database` en IO, exponer el estado de carga y conservar el layout y los textos actuales.
- **Hecho:** el repositorio y los ánimos se cargan en `LaunchedEffect` sobre `Dispatchers.IO`; mientras tanto la UI sigue mostrando el ánimo base y las interacciones se ignoran.
- **Test:** no aplica test puro; es orquestación Android/Room y el comportamiento se mantiene.
- **Verificación:** worktree aislado sobre HEAD (el árbol principal tenía WIP de otra sesión en `ui/theme`, no se tocó): `assembleDebug` + suite completa **397 tests, 0 fallos, 1 saltado**.
- **Commit:** `1180e51`.

### F16.2 · Movimiento reducido del retrato integrado (QA + Ingeniería Compose)
- **Plan:** revisar que la integración respete movimiento reducido y presupuesto por tier; corregir lo que falte.
- **Hallazgo:** el retrato de producción dibujaba partículas ambientales/burst en movimiento reducido (el prototipo las quitaba, el host no).
- **Hecho:** `CamadaVisibility.effectiveLayers` centraliza la regla y la usan el prototipo y producción; test puro añadido.
- **Presupuesto:** verificado `animatedIds` (héroe + visibles, máx. 1/2/4) y reloj creado solo con tarjeta visible.
- **Verificación:** misma corrida aislada (397 tests, 0 fallos, 1 saltado). **Commit:** `67bf92f`.
- **Árbol principal:** suite completa posterior → **413 tests, 0 fallos, 1 saltado**.
- **Revisión de movimiento:** APROBAR con observaciones (`MOTION_REVIEW.md`): reveal de 1.200 ms frente al token de 520 ms, stagger de 70 ms frente a 24 ms y pausa por ciclo de vida no explícita.

### F16.3 · Medición release de la pestaña Gatos (Rendimiento)
- **Plan:** instalar un release firmado con clave debug, navegar a Gatos, resetear `gfxinfo`, dejar animar y capturar `gfxinfo`/`framestats` en `docs/camada/`.
- **Resultado (01:17, dispositivo por Wi-Fi, pantalla 60 Hz):** Gatos 975 frames, 0 % jank moderno (1,33 % legacy), frame p50/p95/p99 = 18/19/21 ms, GPU p95 5 ms, UI p95 1,0 ms, draw p95 14,1 ms. Línea base Partidas: p50/p95 = 8/12 ms. El frame medio supera el presupuesto teórico de 16,7 ms: “al límite”, no holgado.
- **Advertencias:** `animator_duration_scale = 0,5`, solo 1 gato revelado y release sin R8. Evidencia en `docs/camada/perf/`; análisis en `PERF_GATOS.md`.

## Cierre

- [x] Suite completa en verde.
- [x] `:app:assembleRelease` y APK release sin el host ni los previews de debug.
- [x] QA de implementación y correcciones.
- [x] Verificación visual en dispositivo de los dos caminos de blur.
- [ ] Decisiones de producto pendientes (ritmo 2/3 en producción, integración en la pestaña Gatos, retratos definitivos).
