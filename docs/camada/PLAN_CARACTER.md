# Plan de caracterización viva · La camada

**Estado:** propuesto · pendiente de QA de plan
**Autor:** sesión del prototipo (Ingeniería Compose + Diseño de experiencia)
**Base:** `BRIEF_CARACTER.md` v0.1 (commit `0f041dd`)
**Fecha:** 2026-12-21
**Regla de esta fase:** no se toca código hasta que QA apruebe este plan.

## 1. Objetivo

Convertir el prototipo de “retrato que se mueve” en **un personaje que habita la
tarjeta**: rig articulado, drivers desfasados, motor de comportamientos con
micro-eventos, personalidad por gato y un reveal con beats. Todo determinista,
sin allocaciones por frame, sin dependencias nuevas, sin assets binarios y con
presupuesto por tier.

## 2. Diagnóstico y enfoque

Lo que hay hoy es una tarjeta con:

- un retrato estático dibujado por capas;
- una respiración que escala el conjunto;
- un parpadeo y partículas.

Lo que falta no es “más animación”, sino **lenguaje corporal**: que la cabeza
ladee, la oreja escuche, la cola siga con retraso, la mirada cambie y el gato
reaccione a su ánimo y a su afinidad. La propuesta es un rig mínimo y un
director de comportamientos, no un motor de física.

## 3. Lo que parece excesivo o poco valioso (opinión honesta)

El brief es bueno, pero no todo rinde igual en una tarjeta de ~170 dp:

| Propuesta del brief | Postura | Motivo |
|---|---|---|
| Rig completo con **patas y amasado** | **Diferir** o solo tier HIGH | El retrato actual es un busto sin patas. Añadirlas es geometría nueva para un detalle que se ve a 110 dp. Primero cabeza, orejas, ojos, bigotes, cola y cuerpo. |
| **PathMeasure** para el trazo de tinta | **Fase aislada con fallback** | Se puede hacer sin allocaciones (PathMeasure y Path destino memorizados), pero es lo más frágil del plan. Si falla, el reveal cae a rim fade. |
| **Comparativa antes/después** como modo de pantalla | **Solo previews** | Un toggle permanente duplica ramas de estado por poco valor de producto. Dos previews con el mismo `previewTimeMs` comunican lo mismo. |
| **Grano de papel + hojas delanteras + micro-parallax + sombra en oposición** | Partir por tier | Cuatro efectos de profundidad juntos en una tarjeta pequeña pueden costar más de lo que aportan. Grano y sombra en MID; parallax y hojas en HIGH. |
| **11 personalidades con animaciones propias** | **Librería compartida + pesos** | No son 88 animaciones: 8 comportamientos compartidos con pesos, tempo y cooldowns por gato. Si cada gato necesitara un rig distinto, el alcance se multiplica y no hay assets finales aún. |
| **Blur del teaser que “respira”** | **No por frame** | En `PREBLURRED` cada radio nuevo regenera el bitmap. Respira la silueta (pose, escala, opacidad) y, como mucho, se cuantiza el blur en 2 pasos lentos. En `NATIVE` se evalúa si el cambio de radio es barato. |
| **≥ 6 micro-comportamientos** | De acuerdo | Se proponen 8 clases de evento. |

## 4. Arquitectura propuesta

Se mantiene la frontera actual: **lógica pura testeable** en JVM y **render** en
Compose. Lo nuevo va en un subpaquete `character/` para no inflar `logic/`.

```
app/src/main/java/mdv/chess/app/ui/cats/
├── model/
│   └── CamadaModels.kt              # se extiende: BehaviorKind, ParticleKind, RigPart
├── character/
│   ├── CatPersonality.kt            # 11 arquetipos: pesos, tempo, energía
│   ├── CamadaDrivers.kt             # relojes puros: breath, blink, saccade, tail, ear, mood
│   ├── CamadaBehavior.kt            # evento, envolvente, scheduler y evaluación por frame
│   └── CamadaRevealTimeline.kt       # beats del reveal como funciones del tiempo
└── render/
    ├── CatRig.kt                    # pose escalar por parte + transformaciones acotadas
    ├── CatPortrait.kt               # geometría separada: cabeza, orejas, ojos, bigotes, cola
    ├── CatParticles.kt              # polvo, luciérnaga, pétalo, chispa + profundidad
    ├── CamadaCards.kt               # orquesta rig, drivers, comportamientos y beats
    └── CamadaPrototypeScreen.kt     # scrubber temporal y controles de QA

app/src/debug/java/mdv/chess/app/ui/cats/preview/CamadaPreviews.kt  # @Preview estáticos
app/src/test/java/mdv/chess/app/ui/cats/character/                  # suites puras
```

### Regla de pureza

Las funciones de `character/` no importan Android ni Compose. Devuelven escalares
o llenan buffers reutilizados; nunca crean objetos por frame.

```kotlin
// Por frame: cero allocaciones
fun evaluate(plan: CamadaBehaviorPlan, timeMs: Long, out: FloatArray)
```

`CatRigPose` **no** se crea por frame. El rig expone funciones escalares
(`headTiltDeg(t, seed)`, `tailAngleDeg(t, seed, segment)`, …) y el dibujo las
aplica con `withTransform`. Los tests las llaman por separado.

## 5. Rig

| Parte | GDL | Rango (se clampa en lógica) | Pivote (100×100) |
|---|---|---|---|
| Cabeza | rotación + traslación | ±4°, ±1,2 u | (50, 48) |
| Oreja izq/der | rotación | ±12° | base de cada oreja |
| Ojo izq/der | párpado + pupila | párpado 0..1; pupila ±1,2 u; dilatación 0,8..1,15 | centro del ojo |
| Bigotes | lag | ±1,5 u respecto de la cabeza | (41/59, 57) |
| Cola | cadena de 4 segmentos | ±18° por segmento, acumulativo | raíz (78, 88) |
| Cuerpo | escala + traslación | ±1,8 %; ±0,8 u | (50, 70) |
| Patas (si entran) | escala Y | ±5 % | (38/62, 92) |

- La geometría se separa: `headBase` (sin orejas), `earLeft`, `earRight`, `tail`
  (4 segmentos o un path por segmento), `chest`, `pawLeft`, `pawRight`.
- La silueta y el color comparten los mismos paths; solo cambia el paint.
- Todos los valores se clamps en funciones puras con tests.

## 6. Drivers

| Driver | Fórmula | Desfase |
|---|---|---|
| `breath` | Seno asimétrico: inhalar 40 % del periodo, exhalar 60 % | periodo 2,8–3,6 s + jitter por ciclo |
| `blink` | Plan de intervalos 2,8–6,4 s, doble parpadeo 15 %, slow blink al revelar | fase por semilla |
| `saccade` | Objetivo nuevo cada 2–5 s, interpolación corta | independiente por ojo |
| `tail` | `sin(2π·t/periodo − segmento·λ)` con λ ≈ 0,55 rad | onda que viaja |
| `ear` | Twitch ocasional del scheduler | por oreja |
| `ambient` | Fase lenta única | — |
| `reveal` | Timeline lineal 0..1 | — |
| `mood` | Sesgo lento 0..1 desde `CatEmotion` (solo lectura) | por tarjeta |

- **Nunca dos partes en fase:** cada driver suma `hash(catId, parte) % rango`.
- **Loops no metronómicos:** el periodo de cada ciclo se jitterea con
  `hash(seed, ciclo)`.
- Sin reloj de pared: todo es función de `timeMs`, lo que permite scrubber y
  previews deterministas.

## 7. Motor de comportamientos

### Modelo

```kotlin
enum class BehaviorKind { EAR_TWITCH, HEAD_TILT, SLOW_BLINK, TAIL_FLICK, YAWN, STRETCH, GROOM, KNEAD }

data class BehaviorEvent(
    val kind: BehaviorKind,
    val startMs: Long,
    val durationMs: Int,
    val intensity: Float,
)

data class CamadaBehaviorPlan(val events: List<BehaviorEvent>)
```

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

- Arranca tras un silencio inicial de 1,2–2,4 s.
- Un evento a la vez como máximo (los drivers idle siguen en paralelo).
- Ruleta determinista: `Random(hash(seed, índice))`.
- Peso final = `pesoBase(kind) × personalidad[kind] × ánimo[kind] ×
  antiRepetición(último)`; si el último se repite, su peso cae al 20 %.
- Cooldown por clase (oreja 6–10 s, bostezo 20–35 s, estiramiento 25–40 s).
- Duración con jitter dentro de un rango por clase.
- El plan se corta en `horizonMs` (por defecto 120 s) y se regenera en bloques
  del mismo horizonte si el usuario deja la tarjeta abierta más tiempo.

### Envolventes

- `attack` corto (80–160 ms), `hold` y `release` (140–260 ms).
- `envelope(t)` = 0 fuera, rampa de entrada, meseta y salida suave
  (`FastOutSlowIn` aproximada por polinomio, sin crear objetos).
- Squash & stretch solo en eventos con `intensity > 0,6`; nunca en idle.

### Gating por tier

| Tier | Comportamientos permitidos |
|---|---|
| LOW | Ninguno: solo drivers idle (respiración, cola, parpadeo) |
| MID | Oreja, cabeza, slow blink, coletazo |
| HIGH | Todos, incluidos bostezo, estiramiento, lamido y amasado |

Las clases se apagan por datos; el código queda intacto.

## 8. Personalidad

`CatPersonality` contiene:

```kotlin
data class CatPersonality(
    val id: String,
    val archetype: String,
    val weights: Map<BehaviorKind, Float>, // 0,2..2,0
    val breathScale: Float,                // 0,8..1,3
    val tailSpeed: Float,                 // 0,7..1,4
    val blinkScale: Float,                // 0,8..1,3
    val energy: Float,                    // 0..1
)
```

Los 11 arquetipos del brief se registran en una tabla. No hay lógica por gato:
solo datos. Los pesos se normalizan al planificar y se testean (rango, suma,
todos los comportamientos alcanzables por al menos un gato).

## 9. Reveal con beats

`CamadaRevealTimeline` evalúa por tiempo (ms):

| t | Beat | Valor |
|---|---|---|
| 0–150 | Presencia | alpha 0,65; primer movimiento en puntas de bigotes |
| 100–450 | Trazo | `ink` 0..1; las orejas entran 80 ms después |
| 250–800 | Bloom | `bloom` 0..1 desde el pecho; el ojo se colorea a 700 |
| 650–850 | Pop | squash 0,94 → stretch 1,06 → 1; cola con latigazo |
| 800–1200 | Vida | primer slow blink a 1200; primer coletazo; burst desde el borde del bloom |
| 600–900 | Chrome | nombre, ánimo y huellas de progreso |

- Un solo reloj lineal de 0 a 1200 ms; los beats son funciones del tiempo.
- `pop` usa overshoot de keyframes, no un spring por parte.
- Movimiento reducido: fade de 180 ms y estado final.

## 10. Teaser vivo

- Silueta con respiración lenta (0,6×), oreja orientada y punta de cola curva.
- Color filtrado en el borde: rim de `accent` con alpha proporcional a la
  cercanía al desbloqueo (sin revelar la paleta completa).
- Toque: pulso de escala y coletazo amortiguado (opcional, con `onTap`).
- El radio de blur **no** se anima por frame en `PREBLURRED`; se anima la pose.
  En `NATIVE` se decide midiendo, no por fe.

## 11. Partículas con intención y profundidad

`ParticleKind { DUST, FIREFLY, PETAL, SPARK }` con `depth` 0..1.

- **Luciérnaga:** deriva hacia el aura del gato, pulso de alpha.
- **Pétalo:** cae con viento lateral y se asienta.
- **Chispa:** nace en el borde del bloom del reveal, sale y frena.
- **Polvo:** lento, casi estático.
- Profundidad: tamaño/alpha por `depth`; hojas de primer plano con deriva de
  1–2 px; sombra que se mueve en oposición al cuerpo.
- Specs precalculadas, un solo reloj animado, recorrido por índice.

## 12. Presupuesto por tier

| Tier | Comportamientos | Ambientales | Burst | Profundidad |
|---|---|---|---|---|
| LOW | idle mínimo | 0 | 6 | ninguna |
| MID | 4 clases | 3 | 8 | grano + sombra |
| HIGH | 8 clases | 5 | 12 | pétalos + parallax |

Además: máximo de transformaciones por tarjeta (≤ 10), un `Canvas` por
tarjeta, y ningún `listOf`/`Path`/`Brush` dentro del dibujo.

## 13. Accesibilidad

- `effectiveReducedMotion = switch ∨ ajuste del sistema ∨ preview estático`.
- Con movimiento reducido: fade de 180 ms, sin eventos, sin partículas, sin
  parallax; el estado se lee por texto y forma.
- `contentDescription` útil y área táctil de 48 dp si el teaser es tocable.
- Contraste de textos ≥ 4,5:1; tamaños mínimos de 10 sp.

## 14. Tests (JVM, sin Android)

| Suite | Casos |
|---|---|
| `CatPersonalityTest` | 11 gatos, pesos en rango, tempo en rango, todo comportamiento alcanzable, sin NaN |
| `CamadaDriversTest` | determinismo; rango; desfase entre gatos; respiración asimétrica; jitter de periodo; fase de cola propaga; saccade cambia |
| `CamadaBehaviorTest` | plan determinista; horizonte; cooldown; no repetición inmediata; un evento activo; gating por tier; ánimo cambia la distribución; envolvente 0/1/0 |
| `CamadaRevealTimelineTest` | orden de beats; rangos; overshoot del pop; estado final estable; movimiento reducido |
| `CatRigMathTest` | límites de cabeza/oreja/cola/patas; lag de bigotes; valores finitos con tiempo extremo y semilla 0 |
| `CamadaTierTest` | presupuestos LOW/MID/HIGH; LOW sin eventos; MID subconjunto; HIGH completo |

Regla de test: nada tautológico (no comparar una función consigo misma); cada
caso debe poder fallar si se cambia una constante.

## 15. Previews

1. `Character · scrubber` — t = 120, 350, 550, 700, 900, 1300 ms.
2. `Character · revelado` — tarjeta con `previewTimeMs` fijo.
3. `Character · personalidades` — 11 miniaturas con el arquetipo.
4. `Character · tiers` — LOW / MID / HIGH.
5. `Character · movimiento reducido`.
6. `Character · teaser vivo` — 3 cercanías.
7. `Character · comparativa` — plano vs habitado, mismo tiempo.
8. `Character · inspector` — eventos activos y pesos en una tabla.
9. `Character · fuente grande`.

Todos con tiempo fijo y sin transiciones infinitas (en preview se fuerza el
modo estático).

## 16. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Explosión de alcance (11 gatos × 8 eventos × tiers) | Librería compartida + tabla de datos; fases con gate |
| Coste por frame del rig articulado | ≤ 10 transforms, tier gating, sin allocaciones, medición en previews |
| Refactor de geometría rompe el look actual | `rigEnabled = false` conserva el retrato actual; comparativa en preview |
| `PathMeasure` con allocaciones o artefactos | Fase aislada, objetos memorizados, fallback a rim fade |
| Blur “respirando” regenera bitmaps | Animar pose, no radio; cuantizar si hace falta |
| Sin host debug no hay verificación en dispositivo | Se declara explícitamente: esta fase se verifica con tests JVM y compilación de previews, no en hardware |
| Personalidades percibidas como iguales | Pesos y tempo diferenciados; aceptar que el arte final vendrá después |
| “Sin allocaciones” no se prueba solo | Regla de revisión + tests de determinismo; QA revisa el código |

## 17. Orden de commits (unidad por commit)

1. `docs(camada): plan de caracterizacion viva`
2. `feat(camada): personalidad y drivers deterministas del rig`
3. `feat(camada): motor de comportamientos con envolventes y gating`
4. `feat(camada): timeline de reveal por beats`
5. `feat(camada): rig articulado de cabeza, orejas, ojos, bigotes y cola`
6. `feat(camada): teaser vivo y particulas con intencion`
7. `feat(camada): previews con scrubber e inspector de comportamiento`
8. `docs(camada): QA de caracterizacion y lecciones`

Cada commit compila y mantiene la suite verde. El host debug **no** se repone.

## 18. Criterios de aceptación

- [ ] Rig ≥ 6 partes articuladas (cabeza, 2 orejas, 2 ojos, bigotes, cola,
      cuerpo) y ≥ 3 drivers desfasados.
- [ ] 8 clases de micro-comportamiento, con pesos por personalidad y ánimo.
- [ ] Reveal con ≥ 5 beats distinguibles.
- [ ] LOW sigue vivo: respiración + cola + parpadeo, sin partículas.
- [ ] Determinismo total por `catId`; scheduler, envolventes y rig con tests puros.
- [ ] Sin allocaciones por frame; sin dependencias nuevas; sin assets binarios.
- [ ] Previews: scrubber, inspector y comparativa.
- [ ] Producción intacta: `CatsSection`, `CatIntroDirector`, `CatRival`, Room y
      `cats_manifest.json` sin cambios; ritmo de producción 1/3.

## 19. Preguntas para QA / Product Owner

1. ¿El prototipo debe abrir en ritmo 1/3 para espejar producción, o se mantiene
   2/3 como demo del brief original?
2. ¿Se acepta difuminar “respirando” solo la pose del teaser y no el radio?
3. ¿Patas/amasado entran en esta fase o quedan para una segunda?
4. ¿La comparativa antes/después basta como previews o se quiere un toggle?
5. Sin host debug, ¿la evidencia visual de esta fase son previews compiladas y
   capturas de tests, sin dispositivo? (La restricción lo impone.)
