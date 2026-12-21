# Diseño · La camada

**Rol autor:** Diseño de experiencia
**Revisión:** pendiente QA de plan
**Base visual:** tema `BOTANICAL` (papel cálido, tinta suave y verdes con hojas),
retrato de gato vectorial propio, sin assets de terceros.

## 1. Principios

1. **Colección viva, no tienda**: cada gato se descubre; no hay monedas, cofres ni
   compras (coherente con `CatEventDirector`).
2. **Capas legibles**: el estado se entiende aun sin animación (forma, brillo,
   candado, texto). La animación amplifica, no informa sola.
3. **Gama baja primero**: todo lo caro es opcional y se apaga por tier.
4. **Vectorial**: el retrato se dibuja con `Path`; 0 B de assets nuevos.
5. **Sin engaño**: la silueta muestra la forma real del gato; el teaser difumina,
   pero no cambia la especie ni promete lo que no hay.

## 2. Estados de un gato

| Estado | Forma | Color | Movimiento | Texto |
|---|---|---|---|---|
| `SEALED` | Silueta muy tenue | 8 % de tinta | Ninguno | Candado · “Aún lejos” |
| `TEASED` | Silueta reconocible | 22 % + acento | Blur progresivo estático; respiración mínima | “???” · “A 2 partidas” |
| `REVEALED` | Retrato completo | Paleta completa | Reveal + respiración + parpadeo + partículas | Nombre, especialidad, ánimo |
| `FEATURED` | Igual que revelado | + aura verde | Igual + borde activo | “RIVAL ACTUAL” |

## 3. Composición por capas (orden de dibujo)

```
┌ CatRevealCard ─────────────────────────────────────────────┐
│ 7 CHROME      placa de nombre, ánimo, candado, borde        │
│ 6 BURST        partículas de revelación (una vez)          │
│ 5 AMBIENT      polvo/hojas suspendidas (loop, tier alto)   │
│ 4 FACE         ojos (parpadeo), pupila, nariz, boca, bigotes│
│ 3 BLOOM        color con recorte radial desde el pecho      │
│ 2 SILHOUETTE   forma plana + luz de borde                    │
│ 1 BACKDROP     sombra botánica, halo, textura de papel      │
└────────────────────────────────────────────────────────────┘
```

Cada capa es una función de dibujo independiente y conmutable
(`Set<CamadaLayer>`), para poder inspeccionarlas por separado en previews.

## 4. Línea de tiempo del reveal

> **Sustituida (2026-12-21):** la línea de tiempo canónica del reveal vive en
> [`PLAN_CARACTER.md` §9](PLAN_CARACTER.md). Esta tabla se conserva como
> referencia histórica del prototipo v1.

| t (ms) | Capa | Qué pasa |
|---|---|---|
| 0 | SILHOUETTE | Aparece a escala 0,92; opacidad 0,65; luz de borde |
| 40 | BLOOM | `Animatable` 0→1 con `spring(dampingRatio=0,58, stiffness=380)`; radio radial desde el pecho; el overshoot da el rebote |
| 180 | FACE | Ojos abren en 120 ms; el primer parpadeo se agenda a 1,2–2,4 s |
| 650 | BURST | Si el spring se estabilizó: 700–900 ms de partículas |
| 800 | AMBIENT | Arranca el loop (si el tier lo permite) |
| — | CHROME | Fade del nombre 200 ms al final |

Stagger entre tarjetas: `70 ms × índice`, tope 350 ms. Repetible con una
`revealKey` distinta (botón “Repetir revelación” del prototipo).

## 5. Movimiento idle

### Respiración (desincronizada)

- Periodo por gato: `2800 + hash(catId) % 800` ms.
- Fase inicial: `hash(catId) % periodo` → nunca respiran a la vez.
- Amplitud: `scaleY 1 + 0,018·sin`, `scaleX 1 − 0,006·sin`, `translationY 1 dp·sin`.
- Solo `graphicsLayer`; nunca medidas de layout.
- El gato destacado respira un 20 % más amplio.

### Parpadeo

- Plan determinista por semilla (catId): intervalos de 2,8–6,4 s.
- Cierre 70 ms → retención 20 ms → apertura 110 ms.
- 15 % de probabilidad de doble parpadeo.
- Se dibuja como escala vertical de la abertura del ojo alrededor de su centro.
- Nunca parpadea durante el reveal; empieza 1,2 s después.

### Partículas

| Tier | Ambientales | Burst | Extra |
|---|---|---|---|
| `LOW` | 0 | 6 | Sin blur nativo; respiración única por tarjeta |
| `MID` | 3 | 8 | Blur nativo solo API ≥ 31 |
| `HIGH` | 5 | 12 | Blur nativo + micro-deriva |

- Especificaciones precalculadas una vez (`ParticleSpec` inmutable).
- Un solo `Float` animado por sistema; las posiciones se derivan con seno/coseno.
- Sin `remember` por partícula ni listas nuevas por frame.

## 6. Teaser con blur progresivo

```
juegosEnCiclo: 0        1        2        (3 = desbloqueo)
blur:         18dp     12dp     6dp  →   0
buckets:       4        3        2        1
```

- `progreso = juegosEnCiclo / 3`; el radio baja de forma lineal.
- Se cuantiza a 4 buckets para que el fallback preblureado se genere una sola vez
  por bucket y tamaño.
- **API ≥ 31 y tier ≥ MID:** `Modifier.blur(radio)` (RenderEffect).
- **API < 31 o tier LOW:** bitmap preblureado en runtime (retrato dibujado a 1/8
  de tamaño y escalado con filtro bilineal), cacheado en `remember`.
- **Tier LOW extremo (isLowRamDevice y pantalla pequeña):** velo translúcido, sin
  bitmap.
- Interfaz `BlurSource` para que en el futuro se empaqueten WebP ya difuminados
  (`assets/cats/blur/<id>_<bucket>.webp`) sin cambiar la UI.

## 7. Accesibilidad

- `contentDescription` útil: “Hyper, gato conocido, ánimo Emocionado”,
  “Gato misterioso, se desbloquea en 2 partidas”.
- Área táctil mínima 48 dp.
- Movimiento reducido (`reducedMotion = true`): fade de 180 ms, sin rebote,
  respiración, parpadeo ni partículas; el blur del teaser queda estático.
- Contraste del texto ≥ 4,5:1 sobre el papel; el estado nunca depende solo del color
  (candado + texto + forma).
- La escala de animación del sistema se respeta vía `MotionDurationScale`
  (Compose ya la aplica); el prototipo añade el interruptor explícito.

## 8. Paletas de los 11 gatos

| Gato | id | Pelaje | Marcado | Ojos |
|---|---|---|---|---|
| Hyper | rulo | jengibre cálido | rayas | verde oliva |
| Michis Moso | chismoso | gris humo | atigrado | ámbar |
| Chucho | noctis | pizarra nocturna | máscara | azul pálido |
| Cheto | cheto | crema | mancha de ojo | amarillo |
| Mr. Albóndiga | tamal | beige durazno | liso | negro redondo |
| Pi Signo | rubico | blanco tiza | parche grafito | hielo |
| Melocotón | tostada | durazno | atigrado suave | avellana |
| Nieves | copito | plata | liso | azul cielo |
| Pin Pon | turbo | naranja | rayas | verde |
| El Babas | sardina | arena | moteado | turquesa |
| Copi | mopa | carey gris/crema | calicó | ámbar |

Todas desaturadas para convivir con el tema botánico; el acento verde se reserva
para “rival actual” y progreso.

## 9. Integración con el juego

- `CamadaRhythm` decide cuántos gatos son visibles y cuál es el rival.
- `CamadaPatternLink` recibe `PlayerPatterns` (ya calculado por
  `PlayerPatternAnalyzer`/`CatRival.patterns`) y `CatPatternAdapter`, y devuelve:
  - `affinity` 0..1 → intensidad del aura y orden del grid;
  - `teaserRelief` 0..1 → reduce el blur del próximo gato si encaja con tus
    patrones (curiosidad informada, sin revelar el nombre);
  - `reason` corto para la UI (“refuerza tu táctica”).
- El ánimo viene de `CatStateRepository` en producción; el prototipo usa
  `baseEmotion` para poder renderizar en preview sin Room.

## 10. Lista de previews

1. Pantalla completa · tema botánico claro · 1 revelado + teaser + sellados.
2. Pantalla completa · tema oscuro táctico.
3. Gato revelado con progreso 0 / 0,35 / 1.
4. Teaser a 0, 1 y 2 partidas del desbloqueo.
5. Inspector de capas (7 miniaturas acumulativas).
6. Tier LOW sin partículas.
7. Movimiento reducido.
8. Fuente grande (accesibilidad).
