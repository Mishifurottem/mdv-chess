# Plan de caracterización viva · La camada (v2)

**Estado:** v3 · v2 aprobado con correcciones + fase Retrato v2 · pendiente de QA del retrato
**Autor:** sesión del prototipo (Ingeniería Compose + Diseño de experiencia)
**Base:** `BRIEF_CARACTER.md` v0.1 + `QA_PLAN_CARACTER.md` (commit `523f3f3`)
**Fecha:** 2026-12-21
**Regla:** no se escribe código de caracterización hasta que QA apruebe este plan.
**Nota:** la Fase 0 de correcciones base ya está aplicada y registrada en `ACTIVITY_LOG.md`; este documento no la repite.

## 1. Objetivo

Convertir el prototipo en **un personaje que habita la tarjeta**: rig articulado,
drivers desfasados, motor de comportamientos con reglas de composición,
personalidad acotada y reveal con beats. Determinista, sin allocaciones por
frame, sin dependencias nuevas, sin assets binarios y con presupuesto por tier.

## 2. Cambios respecto de v1 (resumen de lo que pidió QA)

| Tema | v1 | v2 |
|---|---|---|
| Comportamientos | 8 clases | **4 en v1** (oreja, cabeza, slow blink, coletazo); bostezo, lamido, estiramiento y amasado → P1 |
| Personalidad | 11 perfiles | **4 arquetipos paramétricos** reutilizados por los 11 gatos |
| Composición | eventos “en paralelo al idle” | Prioridad explícita y **máx. 1 micro-evento**; partes con dueño |
| Timeline | tabla mezclada con el diseño | **Timeline canónico** que sustituye `DESIGN.md` §4, con solapes y partes |
| Presupuesto | tabla parcial | Tarjetas animadas, eventos concurrentes, transforms y capas de profundidad, con test |
| Retrato | icono vectorial plano | anatomía, pelaje por capas, marcas, ojos, posturas y profundidad (`BRIEF_RETRATO_V2.md`) |
| Gates | criterios de aceptación | Gates ejecutables (build, release, suite, producción intacta, reduced motion, API 26 declarada) |

## 3. Lo que sigue pareciendo excesivo o poco valioso

| Propuesta | Postura v2 | Motivo |
|---|---|---|
| Patas y amasado en v1 | **P1** | QA §3.3 lo decide así; el §2.3 del mismo documento lo listaba en v1. Se resuelve por la respuesta explícita: sin patas no hay amasado. |
| `PathMeasure` para el trazo | Fase aislada con fallback | Se puede hacer sin allocaciones, pero es lo más frágil. Si no pasa QA visual, cae a rim fade. |
| Comparativa antes/después como modo | Solo previews | QA lo confirma: sin toggle permanente. |
| Profundidad completa en todos los tiers | Partida por tier | Grano y sombra en MID; pétalos y parallax en HIGH. |
| 11 personalidades con animaciones propias | 4 arquetipos | QA exige máximo 4; los 11 gatos se asignan a esos perfiles. |
| Blur del teaser respirando por frame | Pose, no radio | En `PREBLURRED` cada radio regenera bitmap; QA acepta animar la pose y cuantizar el radio solo en `NATIVE` si se mide que es barato. |
| ≥ 6 micro-comportamientos en v1 | **No alcanzable en v1** | Con 4 clases y rig sin boca/patas no hay 6. El criterio pasa a: ≥ 3 eventos con peso > 0 por gato en v1; ≥ 6 en P1. Se dice en vez de inflarlo. |
| 11 geometrías de marca únicas | 8 primitivas parametrizadas | Cada gato conserva una combinación única sin multiplicar paths. |

## 4. Arquitectura

Se mantiene la frontera **lógica pura JVM** / **render Compose**. Lo nuevo va en
`character/`.

```
app/src/main/java/mdv/chess/app/ui/cats/
├── model/
│   └── CamadaModels.kt              # BehaviorKind, ParticleKind, RigPart…
├── character/
│   ├── CatPersonality.kt            # 4 arquetipos + asignación de 11 gatos
│   ├── CamadaDrivers.kt             # breath, blink, saccade, tail, ear, mood
│   ├── CamadaBehavior.kt            # evento, envolvente, scheduler, composición
│   └── CamadaRevealTimeline.kt       # beats canónicos
└── render/
    ├── CatRigMath.kt                # pose escalar acotada por parte (puro)
    ├── CatPortraitSpec.kt           # datos por gato: paleta, marca, postura, detalle
    ├── CatPortrait.kt               # geometría articulada y dibujo
    ├── CatParticles.kt              # polvo, luciérnaga, chispa, pétalo
    ├── CamadaCards.kt               # orquesta drivers, comportamientos y beats
    └── CamadaPrototypeScreen.kt     # scrubber temporal y controles de QA

app/src/debug/java/mdv/chess/app/ui/cats/preview/CamadaPreviews.kt
app/src/test/java/mdv/chess/app/ui/cats/character/   # suites puras
```

### Pureza

`character/` no importa Android ni Compose. Las funciones por frame llenan
buffers reutilizados:

```kotlin
fun evaluate(plan: CamadaBehaviorPlan, timeMs: Long, out: FloatArray)
```

`CatRigMath` devuelve escalares (`headTiltDeg`, `earAngleDeg`, `tailAngleDeg`,
`pupilOffset`, …), no un objeto de pose por frame.

## 5. Rig v1

| Parte | GDL | Rango | Pivote |
|---|---|---|---|
| Cabeza | rotación + traslación | ±4°, ±1,2 u | (50, 48) |
| Oreja izq/der | rotación | ±12° | base de cada oreja |
| Ojo izq/der | párpado + pupila | párpado 0..1; pupila ±1,2 u; dilatación 0,8..1,15 | centro del ojo |
| Bigotes | lag | ±1,5 u | (41/59, 57) |
| Cola | cadena de 4 segmentos | ±18° por segmento, acumulativo | (78, 88) |
| Cuerpo | escala + traslación | ±1,8 %, ±0,8 u | (50, 70) |

**v1 = 6 partes articuladas.** Patas → P1 (requiere geometría nueva).

- La geometría se separa: `headBase` sin orejas, `earLeft`, `earRight`, `tail`
  por segmentos, `chest`.
- La silueta y el color comparten paths.
- Todo valor se clampa en funciones puras con tests.

## 6. Drivers y reglas de composición

### Semilla

```
seed(parte, evento) = hash(catId, partIndex, eventIndex)
```

Nunca dos partes comparten fase. El periodo de cada ciclo se jitterea con
`hash(seed, ciclo)` para que los loops no sean metronómicos.

### Prioridad (de mayor a menor)

```
reveal > reacción > micro-evento (máx. 1) > idle
```

- **Reveal:** durante los beats, el rig sigue la timeline y no se mezclan
  micro-eventos.
- **Reacción:** al terminar el reveal, un gesto corto según afinidad (alta →
  se yergue y mira; baja → se relaja y slow blink).
- **Micro-evento:** uno como máximo. Tiene dueño de partes; otro evento no puede
  empezar hasta que el anterior termine (se permite un gap de 0 ms, pero sin
  solape).
- **Idle:** respiración, cola y parpadeo corren siempre; si una parte está tomada
  por un evento, el idle de esa parte se atenúa, no se suma.

La mezcla es explícita: cada parte tiene un único dueño por frame y los pesos
`idleWeight` / `eventWeight` se calculan con la envolvente. No hay suma ciega.

### Drivers

| Driver | Fórmula | Nota |
|---|---|---|
| `breath` | seno asimétrico: inhalar 40 %, exhalar 60 % | periodo 2,8–3,6 s + jitter |
| `blink` | intervalos 2,8–6,4 s, doble 15 %, slow blink al revelar | fase por semilla |
| `saccade` | objetivo cada 2–5 s | **fusionado en los ojos**: es su consumidor |
| `tail` | `sin(2π·t/periodo − segmento·λ)` | λ ≈ 0,55 rad |
| `ear` | twitch del scheduler | por oreja |
| `ambient` | fase lenta única | — |
| `reveal` | timeline 0..1 | — |
| `mood` | sesgo lento desde `CatEmotion` (solo lectura) | — |

## 7. Motor de comportamientos v1

### Eventos v1 (rig real)

| Clase | Partes | Duración | Pool |
|---|---|---|---|
| `EAR_TWITCH` | 1 oreja | 120–220 ms | siempre |
| `HEAD_TILT` | cabeza + bigotes | 400–700 ms | siempre |
| `SLOW_BLINK` | 2 ojos | 500–800 ms | siempre |
| `TAIL_FLICK` | cola | 350–600 ms | siempre |

**P1:** `YAWN`, `GROOM`, `STRETCH` (necesitan boca y patas) y `KNEAD` (patas).
No se implementan en v1.

Cada arquetipo debe dar peso > 0 a **≥ 3** de las 4 clases, y cada gato hereda su
arquetipo. Test de esa invariante.

### Scheduler

```kotlin
fun plan(
    seed: Int,
    personality: CatPersonality,
    mood: CatEmotion,
    tier: CamadaPerformanceTier,
    horizonMs: Long,
): CamadaBehaviorPlan
```

- Silencio inicial 1,2–2,4 s.
- Un evento a la vez; gap mínimo de 0,4–1,2 s.
- Ruleta determinista `Random(hash(seed, índice))`.
- Peso = `base × personalidad × ánimo × antiRepetición`.
- Anti-repetición: el último baja al 20 %.
- Cooldown por clase (oreja 6–10 s, blink 8–12 s, tilt 8–14 s, cola 5–9 s).
- Horizonte por bloques de 120 s.

### Envolvente

`attack` 80–160 ms, `hold`, `release` 140–260 ms; polinómica sin objetos. Squash &
stretch solo en eventos con intensidad > 0,6; nunca en idle.

### Composición: test

- Dos eventos no comparten partes en el mismo instante.
- No hay solape entre eventos.
- El reveal bloquea micro-eventos.
- La reacción gana al micro-evento.

## 8. Personalidad v1: 4 arquetipos

| Arquetipo | Rasgo | Asignación provisional |
|---|---|---|
| `ENERGETIC` | cola rápida, orejas inquietas | Hyper, Pin Pon, Copi |
| `CURIOUS` | cabeza ladeada, mirada que busca | Michis Moso, Cheto, El Babas, Pi Signo |
| `CALM` | slow blink, quietud | Chucho, Melocotón, Nieves |
| `SLEEPY` | respiración amplia, poca cola | Mr. Albóndiga |

```kotlin
data class CatPersonality(
    val id: String,
    val archetype: PersonalityArchetype,
    val weights: Map<BehaviorKind, Float>, // 0,2..2,0
    val breathScale: Float,                // 0,8..1,3
    val tailSpeed: Float,                 // 0,7..1,4
    val blinkScale: Float,                // 0,8..1,3
    val energy: Float,                    // 0..1
)
```

Los 4 perfiles son datos; los 11 gatos solo los referencian. Tests: 11 ids
cubiertos, sin NaN, mismos pesos para el mismo `catId`, cada arquetipo usado,
pesos normalizados.

## 9. Timeline canónico del reveal

**Este timeline sustituye `DESIGN.md` §4.** Ordenado por inicio. Hay solapes a
propósito.

| Inicio–fin | Beat | Valor | Partes afectadas | Solape |
|---|---|---|---|---|
| 0–150 | Presencia | alpha 0,65; inhalación | bigotes (puntas), cuerpo | — |
| 100–450 | Trazo | `ink` 0..1 | cabeza, orejas (entran +80 ms) | presencia |
| 250–800 | Bloom | `bloom` 0..1 desde el pecho; ojo a 700 | pecho, cabeza, ojos | trazo |
| 590–700 | Anticipación | inhala y se agacha 1–2 % | cuerpo, cola | bloom |
| 600–900 | Chrome | nombre, ánimo, huellas | texto (fuera del Canvas) | bloom |
| 700–820 | Pop | squash 0,94 → 1,06 → 1; latigazo de cola | cuerpo, cola | bloom |
| 820–1200 | Vida | slow blink a 1200; coletazo; burst desde el borde | ojos, cola, partículas | pop |

Preview estático obligatorio en el **punto medio** de cada beat:
`75, 275, 525, 645, 750, 760, 1000` ms (ordenados).

## 10. Teaser vivo

- Silueta con respiración lenta (0,6×), oreja orientada y punta de cola curva.
- Color filtrado en el borde: alpha proporcional a la cercanía al desbloqueo.
- Toque: pulso y coletazo amortiguado (parámetro `onTap`).
- **El blur no respira por frame.** Se anima la pose; en `NATIVE` se cuantiza el
  radio en pasos lentos solo si se mide que es barato.

## 11. Partículas con intención y profundidad

`ParticleKind { DUST, FIREFLY, SPARK, PETAL }` + `depth` 0..1.

- Luciérnaga: deriva al aura; pétalo: viento y asentamiento; chispa: nace en el
  borde del bloom; polvo: casi estático.
- Profundidad: tamaño/alpha por `depth`; hojas delanteras 1–2 px; sombra en
  oposición al cuerpo.
- Specs precalculadas, un reloj, recorrido por índice.

## Fase Retrato v2

**Base:** `BRIEF_RETRATO_V2.md` v0.1. No sustituye el rig ni el motor: les da
una anatomía mejor. La identidad del gato nunca depende del tier.

### Alcance

- Rehacer la geometría del retrato: anatomía, pelaje por capas, marcas, ojos,
  posturas y profundidad.
- Una sola luz (arriba-izquierda) y tres valores: tinta, tono medio y luz.
- Sin bitmaps ni dependencias: todo `Path`/`draw*` con objetos memorizados.

### Orden de dibujo (fijo, inspeccionable por capas)

```
1 cola (detrás, con mechones)      6 ojos: esclerótica, iris, pupila, brillo, párpado
2 orejas exteriores + interior    7 nariz, boca, raíces de bigotes
3 cuerpo / cuello / pecho         8 pelaje: contorno, mejillas, ruff
4 cabeza: mejillas, mentón, hocico 9 sombra bajo el mentón + oclusión
5 marcas                         10 rim light
```

El inspector de previews puede aislar cada paso.

### Anatomía y pelaje

- Silueta con mechones irregulares: nunca un círculo perfecto.
- 2–3 capas de tono (base, sombra, luz); mechones ≥ 2 px a 112 dp.
- Zonas: mejillas, pecho, base de orejas y cola.
- 2–3 planos (orejas detrás, cabeza, pecho delante). El parallax mínimo solo
  en HIGH y reutiliza las transformaciones del rig.

### Marcas

- 8 primitivas parametrizadas: rayas, máscara, parche, calicó, moteado,
  atigrado, liso y difuso; cada gato combina posición, escala, rotación y tono.
- Única combinación por gato sin 11 geometrías bespoke.
- Se clipean a la forma del cuerpo/cabeza: siguen el volumen, no son pegatinas.

### Ojos

- Iris de dos tonos, pupila vertical con dilatación, brillo especular y
  párpado con peso.
- Tres estados: abierto, entrecerrado y cerrado; los controla el blink del rig.
- La pupila dilata en el reveal y el primer parpadeo es slow blink.

### Posturas por arquetipo

| Arquetipo | Silueta |
|---|---|
| `ENERGETIC` | erguido, orejas altas, cola tensa |
| `CURIOUS` | cabeza ladeada, un ojo más abierto |
| `CALM` | párpados pesados, cola en curva |
| `SLEEPY` | acurrucado, ojos estirados |

La postura se implementa como parámetros de geometría (tilt, orejas, squash,
curva de cola), no como cuatro retratos distintos: cambia la **silueta**, no
solo la cara.

### Gates de tamaño

| Tamaño | Debe verse | Se simplifica |
|---|---|---|
| 64 dp (grilla) | gato + marca + postura | bigotes, iris de dos tonos y mechones finos |
| 112 dp (héroe) | ojos y pelaje | detalle completo |
| Pantalla completa | no se rompe ni se pixela | todo |

`PortraitDetail` se deriva del **tamaño**, no del tier: LOW conserva la
identidad completa; lo que se apaga en LOW son partículas y eventos.

### Presupuesto de paths

- ≤ 40 paths por retrato, contados en `CatPortraitSpec`.
- Paths precalculados por gato; nada de `Path()` por frame.
- Test: 11 specs ≤ 40, siluetas únicas y detalle monótono por tamaño.
- 0 bitmaps.

### Previews (3 tamaños × normal/reducido)

- Contact sheet de los 11 a 64 dp.
- 112 dp de los 4 arquetipos.
- Pantalla completa de un gato.
- Movimiento reducido en los 3 tamaños.
- Antes/después al mismo tiempo y tamaño.
- Orden: 64 → 112 → completa.

### Tests

| Suite | Casos |
|---|---|
| `CatPortraitSpecTest` | 11 specs únicos, ≤ 40 paths, detalle monótono, postura por arquetipo, tier no cambia la identidad |
| `CatEyeStateTest` | 3 estados, transición, dilatación acotada, sin NaN |
| `CatMarkingTest` | 11 combinaciones únicas, primitivas válidas, sin NaN |

### Criterios de aceptación

- [ ] Los 11 retratos se distinguen por silueta + marca + postura.
- [ ] Legibles a 64 dp, 112 dp y pantalla completa.
- [ ] Movimiento reducido conserva el retrato estático.
- [ ] Comparativa antes/después en previews, mismo tiempo y tamaño.
- [ ] ≤ 40 paths, 0 bitmaps, 0 dependencias, 0 allocaciones por frame.

### Riesgos

| Riesgo | Mitigación |
|---|---|
| Explosión de paths | 8 primitivas + parámetros + test ≤ 40 |
| Ruido a 64 dp | `PortraitDetail` por tamaño |
| Refactor visual rompe el look | flag `portraitV2Enabled` y comparativa |
| 66 previews (11 × 3 × 2) | contact sheet + 4 arquetipos + 1 completa |
| Posturas indistinguibles | test de silueta distinta por arquetipo |

## 12. Presupuesto medible por tier

| Recurso | LOW | MID | HIGH |
|---|---|---|---|
| Tarjetas animadas | 1 | 2 | 4 |
| Eventos concurrentes | 0 | 1 | 1 |
| Clases de comportamiento (v1) | 0 | 4 | 4 |
| Transforms máximos por tarjeta | 4 | 8 | 12 |
| Capas de profundidad | 0 | 1 (grano+sombra) | 2 (+parallax) |
| Ambientales | 0 | 3 | 5 |
| Burst | 6 | 8 | 12 |
| Blur | velo/preblur | nativo ≥ 31 | nativo |

Test puro del presupuesto: la tabla se cumple, es monótona y el tier LOW no
habilita eventos ni partículas ambientales. Criterio de jank: `gfxinfo` en
release **o se declara no medido** (sin host debug no hay UI en dispositivo).

## 13. Accesibilidad

- `effectiveReducedMotion = switch ∨ ajuste del sistema ∨ preview estático`.
- Test de movimiento reducido: **todos los drivers devuelven 0** y no se
  programa ningún evento.
- Estados congelados legibles: forma + texto + candado, nunca solo color.
- Contraste ≥ 4,5:1; textos ≥ 10 sp; área táctil ≥ 48 dp si el teaser se toca.

## 14. Tests JVM

| Suite | Casos |
|---|---|
| `CatPersonalityTest` | 4 arquetipos, 11 asignaciones, sin NaN, determinismo, ≥ 3 eventos con peso > 0 por arquetipo |
| `CamadaDriversTest` | determinismo; rangos; desfase entre gatos y partes; respiración asimétrica; jitter; cola propaga; sacada consume en ojos; **reduced motion = 0** |
| `CamadaBehaviorTest` | plan determinista; horizonte; gap; cooldown; anti-repetición; 1 evento; sin solape; sin partes compartidas; gating por tier; ánimo cambia distribución; envolvente 0/1/0; prioridad reveal > reacción > evento |
| `CamadaRevealTimelineTest` | orden por inicio; solapes declarados; rangos; overshoot del pop; anticipación antes del pop; estado final; reducido |
| `CatRigMathTest` | límites de cabeza/orejas/ojos/bigotes/cola/cuerpo; valores finitos con tiempo extremo; semilla 0 |
| `CamadaTierBudgetTest` | tabla completa, monotonía, LOW sin eventos/ambientales |
| `CatPortraitSpecTest` | 11 únicos, ≤ 40 paths, detalle por tamaño, tier no cambia identidad |
| `CatEyeStateTest` | 3 estados, transición, dilatación acotada |
| `CatMarkingTest` | 11 combinaciones únicas, sin NaN |

Nada tautológico: cada caso falla si se cambia una constante.

## 15. Previews

1. `Character · scrubber` — t = 120, 350, 550, 645, 760, 900, 1300 ms.
2. `Character · beat presencia / trazo / bloom / anticipación / pop / vida / chrome` — punto medio de cada beat.
3. `Character · personalidades` — 4 arquetipos en 11 miniaturas.
4. `Character · tiers` — LOW / MID / HIGH.
5. `Character · movimiento reducido`.
6. `Character · teaser vivo` — 3 cercanías.
7. `Character · comparativa` — plano vs habitado, mismo tiempo.
8. `Character · inspector` — eventos activos y pesos.
9. `Character · fuente grande`.
10. `Retrato · 64 dp` — contact sheet de los 11.
11. `Retrato · 112 dp` — 4 arquetipos.
12. `Retrato · pantalla completa`.
13. `Retrato · movimiento reducido` en los 3 tamaños.
14. `Retrato · antes/después` al mismo tiempo y tamaño.

Todos con tiempo fijo y sin transiciones infinitas. El scrubber vive **solo en la pantalla**, no como preview permanente de comparación.

## 16. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Matriz 11 gatos × 4 eventos × tiers | 4 arquetipos + librería compartida + tablas |
| Coste por frame del rig | ≤ 12 transforms, tier gating, sin allocaciones |
| Refactor rompe el look | `rigEnabled = false` conserva el retrato actual y permite comparativa |
| `PathMeasure` con artefactos | Fase aislada, objetos memorizados, fallback a rim fade |
| Blur regenerado | Animar pose, no radio |
| Sin host debug | Se declara: verificación por tests JVM + previews compiladas, sin dispositivo |
| Personalidades iguales | Pesos y tempo distintos; el arte final es otra fase |
| “Sin allocaciones” no automatizable | Regla de revisión + determinismo + QA de código |

## 17. Orden de commits

1. `docs(camada): plan de caracterizacion v2 tras QA`
2. `feat(camada): arquetipos y drivers deterministas`
3. `feat(camada): motor de comportamientos con composicion y envolventes`
4. `feat(camada): timeline canonico de reveal`
5. `feat(camada): retrato v2 con anatomia y pelaje por capas`
6. `feat(camada): marcas, ojos y posturas por arquetipo`
7. `feat(camada): rig articulado de cabeza, orejas, ojos, bigotes y cola`
8. `feat(camada): teaser vivo y particulas con profundidad`
9. `feat(camada): previews con scrubber, inspector y 3 tamanos`
10. `docs(camada): QA de caracterizacion y lecciones`

Cada commit compila y mantiene la suite verde. El host debug no se repone.

## 18. Gates ejecutables

- [ ] `:app:assembleDebug`
- [ ] `:app:testDebugUnitTest` (suite completa)
- [ ] `:app:assembleRelease`
- [ ] `git diff --stat` vacío en archivos de producción (`CatsSection.kt`,
      `CatIntroDirector.kt`, `CatRival.kt`, Room, `cats_manifest.json`)
- [ ] Test de movimiento reducido: todos los drivers a 0 y sin eventos
- [ ] API 26 probada **o declarada no hecha**
- [ ] Scrubber solo en pantalla; sin toggle antes/después permanente
- [ ] LOW “sigue vivo”: se cuenta respiración + cola + parpadeo como
      comportamientos activos; los micro-eventos quedan apagados
- [ ] Sin dependencias nuevas ni assets binarios
- [ ] Rig ≥ 6 partes y ≥ 3 drivers desfasados
- [ ] 4 clases de evento v1, cada arquetipo con ≥ 3 pesos > 0
- [ ] Reveal con ≥ 5 beats distinguibles
- [ ] Retrato legible a 64 dp, 112 dp y pantalla completa (previews de los 3)
- [ ] ≤ 40 paths por retrato, 0 bitmaps y tier LOW conserva la identidad
- [ ] Producción intacta y ritmo de producción 1/3

## 19. Respuestas a las 5 preguntas

| # | Pregunta | Respuesta QA/PO | Efecto en el plan |
|---|---|---|---|
| 1 | ¿Prototipo en 1/3 o 2/3? | El prototipo sigue en 2/3 como demo; producción queda en 1/3 | `CamadaConfig.Default` no se toca |
| 2 | ¿Blur respirando solo en pose? | Sí; radio cuantizado solo en `NATIVE` si se mide barato | §10 |
| 3 | ¿Patas/amasado en v1? | P1, no v1 | §5 y §7 |
| 4 | ¿Comparativa como toggle? | Solo previews | §15 |
| 5 | ¿Evidencia sin host debug? | Previews compiladas + tests JVM + build; dispositivo declarado no hecho | §18 |

## 20. Preguntas nuevas

Ninguna bloqueante. Si QA quiere, el punto 3 se puede reabrir porque el
`QA_PLAN_CARACTER.md` §2.3 y §3.3 se contradicen sobre amasado; este plan sigue
la respuesta explícita (§3.3): P1.
