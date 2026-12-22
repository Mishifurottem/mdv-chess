# Sistema de vegetación · Jardín procedural

**Estado:** BORRADOR F2 · pendiente de G2.
**Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4`.
**Base existente:** `ui/components/BotanicalDecor.kt` (Canvas procedural, 5 especies,
crecimiento por scroll, marco vegetal).

**Alcance:** diseño del sistema que se implementará en F7. No modifica la app.

---

## 1. Papel de la vegetación

La planta no es un adorno pegado: es **estructura narrativa**. Marca dónde está el
usuario, cuánto ha avanzado y qué tono tiene la sección. Se dibuja en los márgenes
y en el fondo; nunca sobre texto, botones o piezas.

Tres reglas duras:

1. Si tapa contenido interactivo, está mal.
2. Si obliga a redibujar toda la página en cada frame, está mal.
3. Si desaparece en movimiento reducido, está mal: debe quedar una versión
   estática bella.

---

## 2. Estado actual y deuda

- `BotanicalPageDecor` dibuja una planta protagonista por página según el módulo
  (monstera, helecho, enredadera, musgo, sansevieria) y `BotanicalPageFrame`
  dibuja el marco (hiedra, musgo, trébol, lianas).
- El crecimiento sigue la posición de la página en el visor, cuantizado a 24
  pasos: buena idea, se conserva.
- **Deuda:** se crean `Path`, listas y objetos dentro del dibujo; hay `drawOval`
  repetidos sin caché; el marco y la planta comparten funciones sin separación
  de capas. Contradice la lección “nada de allocaciones dentro del dibujo”.
- Solo se muestra en el tema `BOTANICAL` claro; el resto queda sin vegetación.

El rework no tira esto: lo reorganiza, lo cachea y lo lleva a ambos temas.

---

## 3. Capas

```
┌─────────────────────────────────────────┐
│ 4. TINTE / ATMÓSFERA   (luz, polen)     │  detrás de todo
│ 3. MARCO              (hiedra, lianas) │  delante, recortado a márgenes
│ 2. PLANTA HÉROE       (monstera, …)     │  detrás del contenido
│ 1. SUELO              (musgo, trébol)   │  borde inferior
└─────────────────────────────────────────┘
```

| Capa | Se anima | Se cachea |
|---|---|---|
| Atmósfera | Fase de viento, partículas | Specs de partículas |
| Marco | Viento leve por tramo | Segmentos y hojas |
| Héroe | Crecimiento por scroll + settle | Geometría completa |
| Suelo | Casi estático | Matas |

---

## 4. Matriz por sección

| Sección | Especie héroe | Densidad | Reposo | Respuesta | Nota |
|---|---|---|---|---|---|
| Inicio | Monstera | Media | Viento suave 8–10 s | Settle al centrar | Invernadero de bienvenida. |
| Jugar | Helecho | Baja | Casi estático | Ninguna durante partida | No distraer. |
| Analizar | Sansevieria + cristal | Baja-media | Micro-viento 12 s | Pulso al analizar | Precisión, oscuro, tecnológico. |
| Entrenar | Enredadera | Media | Crecimiento lento | Crece al resolver | Aprendizaje. |
| Biblioteca | Musgo + hiedra | Media | Viento lento 12 s | Hojear al cambiar pestaña | Archivo vivo. |
| Gatos | Musgo/nido | Media | Respiración | Se acomoda al llegar un gato | Convive con la camada. |
| Ajustes | — | Nula | — | — | Cero decoración. |
| Perfil / Estadísticas | (no existen; Q6) | — | — | — | Si algún día se crean: planta de progreso. |

El arranque (`BootScreen`) tiene su propio jardín y **no se toca** en F7.

---

## 5. Modelo geométrico

Espacio normalizado por página `0..1` (x, y), independiente de píxeles.

```
PlantGeometry
├── stems:    List<Stem>      // puntos de una cúbica + ancho + etapa
├── leaves:   List<Leaf>      // kind, x, y, rotación, escala, etapa, capa
├── clumps:   List<Clump>     // x, y, radio, etapa
└── anchors:  List<Offset>    // conexión marco ↔ héroe
```

- **Determinismo:** cada elemento deriva su variación de un hash de
  `(sección, índice, tamaño)`. Nunca `Random` en el dibujo.
- **Etapas:** cada hoja/tallo tiene `startT` y `endT` (0..1). Con crecimiento `g`
  se dibuja si `g > startT`, con progreso local `(g - startT) / (endT - startT)`.
  Así la planta “brota” por segmentos, no escala como imagen.
- **Poda:** solo se recorren elementos visibles; el resto se salta por índice.
- **Reutilización:** las formas base (`monstera`, `helecho`, `hoja oval`,
  `liana`, `musgo`) se construyen **una vez** como `Path` por tamaño y se
  transforman al dibujar.

---

## 6. Arquitectura de dibujo (cero allocaciones por frame)

```
ui/components/plants/
├── PlantSpec.kt       datos por sección (especie, densidad, anclas, presupuesto)
├── PlantGeometry.kt   cálculo puro → PlantGeometry (sin imports de Compose)
├── PlantBudget.kt     tier → contadores
├── PlantRenderer.kt   DrawScope que solo lee geometría y pinta
└── PlantMath.kt       curvas, hash determinista, easing de etapas
```

Reglas del renderer:

1. `PlantGeometry` se calcula en `remember(sección, tamaño, densidad, tier)`.
2. Los `Path` se guardan en un mapa por forma y tamaño; **nunca** se crea un
   `Path` dentro de `DrawScope`.
3. Nada de `listOf(...)`, `Offset(...)` nuevos, ni lambdas por frame.
4. Se dibuja solo cuando cambia la fase cuantizada (12 fps) o el crecimiento
   (24 pasos). El estado se lee en fase de dibujo.
5. El viento se aplica con transformaciones de dibujo por capa, no rehaciendo la
   geometría.
6. El marco frontal se recorta a los márgenes (`clipPath` cacheado por tamaño).

Cada capa es un `Canvas` independiente; el contenido de la página vive en su
propia capa `graphicsLayer` entre ambas, para reutilizar display lists.

---

## 7. Movimiento de reposo

- Fase de viento: `phase = floor(t * 12) / 12` (stop-motion).
- Amplitudes: marco 0,5–1°, tallo 1–2°, hoja 1,5–3°.
- Desfase por capa y por índice para que nada se mueva en sincronía.
- “Boil” estático: imperfección determinista de 2–3 frames en la fase, no ruido
  por frame.
- Polen: posiciones precalculadas; máximo por tier; se dibuja por índice.

---

## 8. Interacción

- El crecimiento sigue la posición de la página en el visor (se conserva).
- Al asentarse la página: un pequeño `settle` (spring) del héroe, una vez.
- Tocar una hoja **no** captura el gesto: la capa de plantas no tiene
  `pointerInput` (los gestos son de la página y del carrusel).
- Entrenar: el crecimiento responde a la racha; nunca bloquea el tablero.
- Gatos: la planta se acomoda cuando aparece un gato, sin colisión.

---

## 9. Presupuesto y degradación

| Tier | Héroes | Tramos de marco | Hojas animadas | Partículas | Viento |
|---|---:|---:|---:|---:|---|
| LOW | 1 | 2 | 0 | 0 | Estático |
| MID | 1 | 4 | 12 | 3 | 12 fps |
| HIGH | 1 | 6 | 24 | 6 | 12 fps |

- El tier se decide una vez por dispositivo (API, RAM, ancho de pantalla),
  reutilizando la misma lógica conservadora ya probada en la camada, pero en un
  archivo propio del sistema de plantas (sin depender de `ui/cats`).
- LOW: se dibuja una vez por asentamiento; conserva la identidad.
- MID/HIGH: fase cuantizada; se detiene al salir de pantalla o de la app.
- Nunca más de un héroe por página visible.

---

## 10. Movimiento reducido

- Planta completa (g = 1), sin viento ni partículas.
- Se conserva el marco y el suelo.
- Cambios de sección: crossfade 120 ms.
- La versión estática debe verse intencional, no como “fallo de carga”.

---

## 11. Ciclo de vida

- Animación solo con `Lifecycle.State.RESUMED`.
- Solo la página visible (o en asentamiento) anima.
- En segundo plano: se detiene y se liberan partículas.
- En `LazyRow`, las páginas vecinas precompuestas no animan hasta ser visibles.

---

## 12. Assets y licencias

- **Solo dibujo procedural propio**: sin imágenes nuevas, sin licencias nuevas.
- Referencias de estudio permitidas: ilustración botánica de dominio público
  (Wikimedia, Biodiversity Heritage Library, Köhler, Curtis) solo como
  inspiración, no se empaqueta ninguna.
- Si en el futuro se empaqueta un asset, debe ser CC0/dominio público verificado
  y registrarse en `ASSET_PROVENANCE.md`.

---

## 13. Archivos previstos y tests

**Producción (F7):**

- `ui/components/BotanicalDecor.kt` (refactor y separación de capas).
- `ui/components/plants/{PlantSpec,PlantGeometry,PlantBudget,PlantRenderer,PlantMath}.kt` (nuevos).
- `ui/theme/BotanicalTokens.kt` (colores de planta).
- `MainActivity.kt` (integración por página, sin cambiar navegación).
- `ChessBoard.kt` (solo la enredadera del tablero, si G2 la conserva).

**Tests JVM (puros, sin Compose gráfico):**

- `PlantGeometryTest`: determinismo (misma semilla → misma geometría), etapas
  monótonas, elementos dentro de límites, conteos por tier.
- `PlantBudgetTest`: matriz API × RAM × pantalla.
- `PlantMathTest`: hash, easing de etapa, cuantización.

No se añaden dependencias.

---

## 14. Criterios de aceptación (G7)

- [ ] Cada sección tiene comportamiento y densidad distintos (matriz §4).
- [ ] Cero allocaciones dentro del draw (revisión de código).
- [ ] LOW degrada a estático pero reconocible.
- [ ] Movimiento reducido = versión estática completa.
- [ ] Pausa fuera de pantalla y en segundo plano.
- [ ] Sin frames > 32 ms en gama media (release, dispositivo).
- [ ] APK sin crecimiento por assets nuevos (solo código).
- [ ] Tests puros verdes.

---

## 15. Pendiente de G2

1. Aprobar la matriz por sección y el tono de cada una.
2. Aprobar la arquitectura de capas y el presupuesto.
3. Confirmar si la enredadera del tablero se conserva o se retira.
4. Aprobar el primer corte (solo Inicio) si se quiere valor antes del rework completo.
