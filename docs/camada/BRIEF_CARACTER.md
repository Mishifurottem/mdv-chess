# Brief de caracterización viva · La camada

**Estado:** borrador v0.1 · pendiente de QA de plan
**Autor:** Orquestador (dirección creativa)
**Destino:** sesión del prototipo Compose de La camada
**Fecha:** 2026-12-21

## 0. Diagnóstico honesto

El prototipo actual es correcto y sólido: capas conmutables, presupuesto por tier,
fallback de blur y cero allocaciones por frame. Pero se percibe como **un retrato
plano que se mueve**: el gato entero escala con la respiración, parpadea y suelta
polvo. No hay lenguaje corporal, no hay intención, no hay reacción.

La animación amplifica el estado, pero todavía no crea **personaje**.

## 1. Norte creativo

> El gato no se anima: **habita** la tarjeta.

Cada gato es un personaje pequeño con lenguaje corporal propio, que reacciona a
ser revelado, al jugador y a su ánimo, dentro del presupuesto de un gama baja.

La referencia mental no es un sticker animado: es **un gato dibujado a tinta
que despierta** sobre papel botánico.

## 2. Principios de animación (obligatorios)

- **Anticipación** antes de cada evento: inhala y se agacha 1–2 % antes del pop.
- **Squash & stretch** solo en eventos (reveal, gesto), nunca en el idle.
- **Follow-through y overlap**: la cola y las orejas llegan tarde a propósito.
- **Nunca dos partes en fase**: desfases deterministas por `catId`.
- **Los loops no son metronómicos**: jitter de periodo determinista.
- **Respiración asimétrica**: inhalar 40 %, exhalar 60 %.
- La animación no informa sola: el estado se entiende **congelado**.

## 3. Rig mínimo por gato

Partes articuladas (no un sistema de huesos genérico):

| Parte | Grados de libertad | Movimiento |
|---|---|---|
| Cabeza | 2 (rotación, desplazamiento) | tilt, asentir, mirar |
| Oreja izq/der | 1 cada una | twitch, orientación |
| Ojo izq/der | 2 (párpado, pupila) | parpadeo, sacadas, dilatación |
| Bigotes | 1 grupo | lag mínimo al girar la cabeza |
| Cola | cadena de 4 segmentos | onda que viaja, coletazo |
| Cuerpo | 2 (escala, desplazamiento) | respiración, squash |
| Patas delanteras | 1 | apoyo, amasado sutil |

Cada parte se transforma **en fase de dibujo** (`withTransform`), con `Path`
precalculados. Nada de `remember` por parte ni objetos por frame.

## 4. Drivers compartidos (relojes)

- `breath(catId)`: periodo y fase propios.
- `blink`: plan determinista con pausas variables y doble parpadeo ocasional.
- `saccade`: la mirada cambia cada 2–5 s.
- `tail`: onda con fase propagada por la cadena.
- `ear`: twitch ocasional.
- `ambient`: polvo, hojas, luciérnagas.
- `reveal`: 0..1 con beats y overshoot.
- `mood`: sesgo lento desde el ánimo (`EmotionEngine`, solo lectura).

Todo deriva de `hash(catId, índiceDeEvento)`: determinista, testeable y
reproducible en preview.

## 5. Motor de comportamientos

Un director por tarjeta elige eventos cortos que se solapan con el idle:

- **Idle base:** respiración + cola + parpadeo.
- **Micro-eventos** (con pesos por personalidad): oreja, giro de cabeza,
  slow blink, bostezo, estiramiento, lamido, amasado, coletazo.
- **Reveal:** secuencia de beats (sección 7).
- **Reacción:** afinidad alta → se yergue y mira al jugador; afinidad baja →
  se relaja y parpadea lento.
- **Rival:** aura verde + postura más erguida.
- **Movimiento reducido:** solo opacidad y escala leve, sin eventos.

Cada evento es una **envolvente corta con duración**, no un loop infinito.

## 6. Personalidad por gato

Arquetipos con pesos ajustables (no definitivos):

| Gato | Arquetipo | Señales |
|---|---|---|
| Hyper | Energético | cola rápida, orejas inquietas |
| Michis Moso | Curioso | cabeza ladeada, mirada que sigue |
| Chucho | Nocturno | slow blink, quietud larga |
| Cheto | Presumido | postura erguida, cola elegante |
| Mr. Albóndiga | Dormilón | bostezo, respiración amplia |
| Pi Signo | Observador | poca cola, mirada fija |
| Melocotón | Mimoso | amasado, orejas relajadas |
| Nieves | Tímido | orejas bajas, mirada que esquiva |
| Pin Pon | Juguetón | coletazos, saltitos mínimos |
| El Babas | Despistado | mirada desfasada, doble blink |
| Copi | Caótico | cambios de ritmo, oreja alterna |

## 7. Coreografía del reveal (beats)

| t (ms) | Beat | Qué pasa |
|---|---|---|
| 0–150 | Presencia | silueta al 65 %, inhala; las puntas de los bigotes se mueven primero |
| 100–450 | Trazo | el contorno se dibuja como tinta (`PathMeasure`); las orejas llegan último |
| 250–800 | Bloom | el color entra acuarela desde el pecho; el ojo se colorea **al final** |
| ~700 | Pop | squash & stretch; cola con latigazo; polvo en las patas |
| 800+ | Vida | primer parpadeo a 1,2 s; primer coletazo; burst sobre el borde del bloom |
| 600–900 | Chrome | el nombre se estampa; el chip de ánimo entra; las huellas de progreso se llenan |

La pupila dilata al revelarse. El primer parpadeo es **slow blink**, no un
parpadeo mecánico.

## 8. Teaser vivo

- La silueta respira más lento y el blur respira con ella.
- Una oreja se orienta hacia el espectador; la punta de la cola se curva.
- Al acercarse el desbloqueo, el color se filtra en los bordes.
- Al tocar: pulso suave y **un gesto amortiguado** (coletazo), como si estuviera
  dentro.

## 9. Partículas con intención y profundidad

- **Luciérnagas** que derivan hacia el aura del gato.
- **Pétalos** con viento y asentamiento.
- **Chispas** que nacen en el borde del bloom y salen con velocidad y arrastre.
- **Profundidad:** grano de papel, hojas en primer plano con deriva de 1–2 px,
  sombra que reacciona en oposición al gato.

Todo con especificaciones precalculadas y un solo reloj animado.

## 10. Presupuesto por tier

| Tier | Comportamientos | Ambientales | Burst | Blur |
|---|---|---|---|---|
| LOW | idle mínimo (respiración + cola + blink) | 0 | 6 | velo o preblureado |
| MID | + micro-eventos | 3 | 8 | nativo solo API ≥ 31 |
| HIGH | + pétalos y micro-parallax | 5 | 12 | nativo + deriva |

Regla: ningún frame asigna. Un solo `Canvas` por tarjeta. Las clases de
comportamiento se apagan por tier, no el código.

## 11. Accesibilidad

- `reducedMotion` apaga eventos y partículas; queda un fade de 180 ms.
- Estados congelados legibles: forma + texto + candado, nunca solo color.
- La escala de animación del sistema se respeta.
- Área táctil mínima 48 dp y `contentDescription` útil.

## 12. Criterios de aceptación

- [ ] ≥ 6 micro-comportamientos distintos en el roster, con pesos por personalidad.
- [ ] Rig ≥ 6 partes articuladas y ≥ 3 drivers desfasados.
- [ ] Reveal con ≥ 5 beats distinguibles.
- [ ] Determinismo total por `catId`; schedules y envolventes como funciones puras con tests.
- [ ] LOW sigue vivo: ≥ 2 comportamientos sin partículas.
- [ ] Sin allocaciones por frame; sin dependencias nuevas; sin assets binarios.
- [ ] Previews: scrubber temporal, inspector de comportamiento y comparativa antes/después.
- [ ] Tests: scheduler, envolventes, gating por tier, pesos de personalidad y determinismo.

## 13. No-objetivos

- No tocar producción: `CatsSection`, `CatIntroDirector`, `CatRival`, Room ni `cats_manifest.json`.
- Mantener el ritmo de producción 1/3 (decisión del Product Owner).
- No reponer el host debug en el manifest.
- No assets de terceros ni binarios nuevos.
- No sonido ni haptics.

## 14. Proceso

1. La sesión del prototipo escribe un plan por fases en `PLAN_CARACTER.md` (sin código aún).
2. QA de plan revisa simplicidad, valor y presupuesto.
3. Implementación por unidades, un commit por unidad.
4. QA de implementación con evidencia.
5. Track en `ACTIVITY_LOG.md` y lecciones en `LESSONS.md` / `docs/agent-lessons.md`.
