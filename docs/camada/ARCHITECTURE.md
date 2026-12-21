# Arquitectura y registro técnico · La camada

**Rol autor:** Orquestador + Rendimiento/assets
**Estado:** prototipo verificable; producción intacta.

## 1. Frontera

La camada es una **capa de presentación de solo lectura** sobre lo que ya existe:

- No escribe en Room, `SharedPreferences`, `CatStateRepository` ni el perfil.
- No introduce compras, moneda ni cofres (`CatEventDirector` sigue siendo la
  única compuerta de llegadas).
- No empaqueta imágenes: el retrato se dibuja con `Path`.
- No cambia la navegación ni `CatsSection`: el prototipo se enciende desde un
  host de debug.

## 2. Estructura de carpetas

```
app/src/main/java/mdv/chess/app/ui/cats/
├── model/
│   └── CamadaModels.kt        # estados, capas, tiers, blur, config, partículas
├── logic/
│   ├── CamadaRhythm.kt        # 2 gatos / 3 partidas, rival / 4, progreso
│   ├── CamadaPatternLink.kt  # PlayerPatterns + PatternAnalyzer -> afinidad
│   └── CamadaSystems.kt      # tier/presupuesto + movimiento determinista
└── render/
    ├── CatPortrait.kt        # paletas, paths 100×100, dibujo por capas
    ├── CamadaCards.kt        # reveal, teaser, sellado, blur, presupuesto real
    └── CamadaPrototypeScreen.kt # pantalla autocontenida con controles

app/src/debug/java/mdv/chess/app/
├── CamadaPrototypeActivity.kt # host solo debug (extras: games/introduced/tier/sdk/reduced)
└── ui/cats/preview/CamadaPreviews.kt # @Preview (no viaja a release)

app/src/debug/AndroidManifest.xml # declara el host; no se fusiona en release

app/src/test/java/mdv/chess/app/ui/cats/logic/
├── CamadaRhythmTest.kt
├── CamadaPatternLinkTest.kt
└── CamadaSystemsTest.kt

docs/camada/                   # este registro
```

## 3. Flujo de estado

```
                 (solo lectura)
StatsStore ──> PlayerSnapshot ──> CatRival.patterns() ──> PlayerPatterns
                                                        │
CatProfile ──────────────> CamadaPatternLink <──────────┘
                              │ affinity / teaserRelief / reason
partidas ──> CamadaRhythm ────┤ earned/introduced/pending/rival
dispositivo ─> CamadaPerformance ─> tier, blurMode, partículas
catId + tier ─> CamadaMotion ──> plan de parpadeo, fases, specs
                              │
                              ▼
             CatRevealCard / CatTeaserCard / SealedCatCard
                              │
                              ▼
        Canvas por capas + chrome de texto accesible
```

Todos los cálculos son puros salvo la lectura del dispositivo
(`rememberCamadaBudget`) y el reloj de animación.

## 4. Modelo de capas

El dibujo es un único `Canvas` por tarjeta; las capas se componen en orden y se
pueden conmutar (`Set<CamadaLayer>`), lo que permite el inspector de previews:

`BACKDROP → SILHOUETTE → BLOOM → FACE → AMBIENT → BURST` y el chrome fuera del
Canvas.

Los estados animados se pasan como `State<Float>` o lambdas y se leen **dentro**
de `graphicsLayer`/`Canvas`: la tarjeta no se recompone por frame.

## 5. Integración propuesta con producción

| Pieza actual | Uso en la camada | Cambio requerido |
|---|---|---|
| `CatsSection.CatCard` | Reemplazable por `CatRevealCard` | Aprobación de UI |
| `CatsSection.TeaserCard` | Reemplazable por `CatTeaserCard` | Aprobación de UI |
| `CatsSection.CatArrivalCard` | Héroe de llegada | Aprobación de UI |
| `CatIntroDirector` | `CamadaRhythm` reproduce su semántica parametrizada | Test cruzado con 1 gato/ciclo |
| `CatEventDirector` | Cola de llegadas; la camada solo presenta | Ninguno |
| `CatPatternAdapter` | Pesos táctico/posicional para la afinidad | Ninguno |
| `CatStateRepository` | Emoción persistida | Ninguno |
| `CatMedia` / `cats_manifest.json` | Futuro proveedor de sprites | Ninguno mientras `image: null` |

El prototipo usa `introduced = 1` por claridad visual. Producción arranca en
`catsIntroduced = 0` hasta pulsar “Conocer”; cambiarlo es una decisión de
producto, no del prototipo.

## 6. Material existente analizado

| Material | Descripción | Licencia / estado | Uso |
|---|---|---|---|
| `imagenes_gatos_mascotas/*.jpeg` (11) | Fotos variadas de gatos reales (negro con corbata, gris de perfil, etc.), sin mapa a los 11 ids | De terceros · `BLOCKED` | **No** se copian ni empaquetan |
| `imagenes_gatos_mascotas/cc0/*.jpg` (7) | Memes de gatos con licencia verificada | CC0/PDM · `VERIFIED` | **No** se usan: no son retratos de personaje ni tienen estilo consistente |
| `tamal_mascot*.png`, `tamal_cartoon_*` | Ilustración de gato naranja rechoncho | Sin procedencia registrada | No se empaqueta hasta aclarar licencia |
| `capturas/05-biblioteca-1.jpeg`, `08-biblioteca-2.jpeg` | UI de `0.3.0-alpha`; la pestaña Gatos no aparece | Capturas históricas | Solo referencia; no son la UI actual |
| Captura actual de Biblioteca → Gatos | Tomada por ADB el 2026-12-21 en el dispositivo de pruebas | Fuera del repo (`/tmp/opencode`) | Documentada en texto; no se commitea binario |

La captura actual muestra: “La camada”, barra 1/11, tarjeta de Hyper
(“Emocionado”, “RIVAL ACTUAL”), teaser “???” con “Próximo encuentro” y la
sección Auditoría de puntos ciegos. El prototipo reemplaza los rectángulos por
retratos vectoriales por capas.

## 7. Fallback de blur (API < 31)

`Modifier.blur` usa `RenderEffect` solo desde API 31; por debajo aplica un blur
software caro. Por eso el modo se decide antes de dibujar:

| Condición | Modo | Implementación |
|---|---|---|
| API ≥ 31 y tier ≠ LOW | `NATIVE` | `Modifier.blur` (RenderEffect) |
| API < 31, o tier LOW sin RAM crítica | `PREBLURRED` | Silueta dibujada a 48–96 px y escalada con filtro bilineal |
| Tier LOW con `isLowRamDevice` | `VEIL` | Silueta + velo translúcido |

El bitmap preblureado se genera una vez por gato+bucket con `remember`; el
tamaño máximo (96×96 ARGB) es ≈ 36 KB y una tarjeta conserva uno solo. No hay
caché global: al salir de composición se libera. La interfaz está preparada para
que, si algún día hay assets con licencia, se carguen WebP ya difuminados sin
cambiar la UI.

## 8. Presupuesto de rendimiento y peso

| Recurso | Límite | Cómo se cumple |
|---|---|---|
| Partículas ambientales | 0 / 3 / 5 | `CamadaBudget` por tier |
| Partículas de burst | 6 / 8 / 12 | Idem |
| Tarjetas animadas | 1 / 2 / 4 | Idem |
| Bitmaps de blur | 1 por tarjeta | `remember(gato, bucket)` |
| Assets nuevos | 0 B | Todo vectorial |
| Código en APK | < 100 KB | Paquete pequeño; previews y host solo debug |
| Total app | ≤ 200 MB | Margen > 186 MB |

Sin allocaciones por frame en el dibujo: paths, specs, colores y offsets se
memorizan; las partículas se recorren con índice.

## 9. Verificación

- Tests JVM de lógica: ritmo, patrones, rendimiento y movimiento.
- `@Preview` de pantalla completa, estados, teaser, tiers, movimiento reducido,
  fuente grande e inspector de capas (compilan en debug).
- Host debug en dispositivo: capturas con blur nativo y con fallback
  preblureado.
- `:app:assembleRelease` para confirmar que el host de debug no viaja.
- La suite completa JVM se corre después de los tests nuevos.

## 10. Decisiones

| # | Decisión | Motivo |
|---|---|---|
| D1 | Ritmo parametrizable `1 + 2·floorDiv(partidas, 3)` | Fórmula única y testeable; el código actual usa 1/3 |
| D2 | `introduced` separado de `earned` | No confundir desbloqueado con presentado |
| D3 | Rival por rotación de roster anclada al slot | Estabilidad dentro del ciclo; la adaptación ocurre al jugar |
| D4 | Retrato vectorial propio | No hay assets con licencia ni mapa de ids |
| D5 | Preblur por bitmap reducido en vez de blur software | Barato en API 26 y medible |
- D6 | Previews y host en `src/debug` | Cero impacto en release |
| D7 | No tocar `CatsSection` todavía | Evitar cambios de UI no aprobados |
| D8 | Sin `ui-tooling` en Gradle | No está en caché offline; el IDE puede aportarlo |
| D9 | Rival anclado a `earned` del inicio del slot | Cambiar `introduced` a mitad de ciclo no altera la rotación |
| D10 | `allIntroduced` derivado de `complete && pending == 0` | No confundir “todos ganados” con “colección presentada” |
| D11 | Movimiento reducido = switch ∨ ajuste del sistema ∨ preview estático | Respeta accesibilidad y permite QA automatizado |

## 11. Preguntas abiertas

1. ¿Se adopta 2 gatos cada 3 partidas también en producción (`CatIntroDirector`)?
2. ¿La camada reemplaza toda la pestaña Gatos o se suma como “colección”?
3. ¿Se licenciarán retratos definitivos o se queda el estilo vectorial?
4. ¿La emoción debe mover la expresión del retrato (ojo, boca) o solo el color?
