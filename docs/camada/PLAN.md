# Plan · La camada (revelación progresiva de gatos)

**Estado:** propuesto · pendiente de revisión QA
**Autor:** Orquestador
**Fecha:** 2026-12-21
**Contexto:** orden maestra v4, fase 2 (gatos); rama `feat/ecosystem-v4`; paquete real `mdv.chess.app`.

## 1. Objetivo

Construir un **prototipo funcional en Jetpack Compose con `@Preview`** del sistema
de revelación de los 11 gatos de *La camada*, por capas:

1. silueta → color con rebote de spring;
2. respiración idle desincronizada;
3. parpadeo aleatorio determinista;
4. burst de partículas + partículas ambientales;
5. teaser con blur progresivo (con fallback real anterior a Android 12).

Debe quedar **listo para integrarse** al repo sin romper la UI actual, sin
dependencias nuevas de runtime, sin assets sin licencia y sin acercarse al
límite de 200 MB.

## 2. Alcance

**Dentro:**

- Paquete aislado `mdv.chess.app.ui.cats` (modelo, lógica pura, render, previews).
- Lógica pura e integrable con `CatIntroDirector`, `CatRival`, `PlayerPatterns` y
  `PatternAnalyzer`.
- Ritmo parametrizado: **2 gatos cada 3 partidas**, rival cada **4**; arranca con
  Hyper (1/11). El código actual de `CatIntroDirector` usa 1 cada 3: se
  parametriza y se documenta la diferencia, sin tocar producción.
- Tests JVM de la lógica pura.
- Host **solo debug** para ver el prototipo en el dispositivo y capturar pantalla.
- Documentación de diseño, arquitectura, assets, decisiones, track y lecciones.

**Fuera (por ahora):**

- Reemplazar `CatsSection` o cambiar la navegación de producción.
- Empaquetar retratos de gatos (`cats_manifest.json` sigue con `image: null`).
- Persistencia nueva en Room o cambios de esquema.
- Sonido, haptics o diálogos por gato.
- Motor de ajedrez.

## 3. Restricciones y hechos verificados

| Hecho | Evidencia |
|---|---|
| minSdk 26, target 36 | `app/build.gradle.kts` |
| Compose BOM 2024.12.01 (Compose 1.7.x) | `gradle/libs.versions.toml` |
| APK debug actual ≈ 13 MB; release con R8 ≈ 3,3 MB | `app/build/outputs`, `docs/STATUS.md` |
| Límite del brief: 200 MB total | Orden del usuario |
| Las 11 fotos de `imagenes_gatos_mascotas/*.jpeg` son de terceros y están `BLOCKED` | `docs/ASSET_PROVENANCE.md` |
| `cats_manifest.json` no tiene ninguna imagen aprobada | `app/src/main/assets/cats_manifest.json` |
| 1/11 gato visible al inicio (Hyper = `rulo`) | `CatIntroDirector.metCount(0) == 1` |
| Sin `RenderEffect` antes de API 31 | Plataforma Android |
| RAM de la máquina: 7,5 GB con poca libre | Riesgo de OOM en Gradle |

## 4. Arquitectura propuesta

```
app/src/main/java/mdv/chess/app/ui/cats/
├── model/CamadaModels.kt        Estados, capas, tiers, modos de blur, config
├── logic/
│   ├── CamadaRhythm.kt          Ritmo 2/3, rotación 4, progreso del teaser
│   ├── CamadaPatternLink.kt     PlayerPatterns + PatternAnalyzer → afinidad acotada
│   ├── CamadaPerformance.kt     Tier por API/RAM/tamaño y presupuesto de partículas
│   └── CamadaMotion.kt          Semillas deterministas: parpadeo, respiración, partículas
├── render/
│   ├── CatPalette.kt            11 paletas + tipo de marcado
│   ├── CatPortraitGeometry.kt   Paths normalizados (sin allocar por frame)
│   ├── CatPortrait.kt          Capas de dibujo del retrato
│   ├── CatParticles.kt         Ambiental y burst sin allocaciones por frame
│   ├── SoftBlur.kt             NATIVO / PREBLURREADO / VELO
│   ├── CatRevealCard.kt        Orquestador de capas + chrome
│   ├── CatTeaserCard.kt        Blur progresivo según cercanía al desbloqueo
│   └── CamadaPrototypeScreen.kt  Grid, controles y estados
└── preview/CamadaPreviews.kt    @Preview estáticos (claro/oscuro, tiers, capas)

app/src/debug/java/mdv/chess/app/CamadaPrototypeActivity.kt   Solo debug
app/src/test/java/mdv/chess/app/ui/cats/logic/*Test.kt
docs/camada/…
```

### Flujo de datos

```
StatsStore/PlayerSnapshot ──> CatRival.patterns() ──> PlayerPatterns
PlayerPatterns + CatProfile ──> CamadaPatternLink ──> afinidad / alivio del teaser
partidas jugadas ──> CamadaRhythm ──> ganados, próximo, rival destacado
dispositivo ──> CamadaPerformance ──> tier, modo de blur, partículas
catId + tier + reducedMotion ──> CamadaMotion ──> plan de parpadeo/respiración
todo ──> CatRevealCard / CatTeaserCard ──> capas de Canvas + chrome
```

Todo es **de solo lectura**: la camada nunca escribe preferencias ni modifica el
perfil del jugador.

## 5. Fases

| Fase | Trabajo | Salida | Gate |
|---|---|---|---|
| F0 | Contexto: código, docs, capturas, sprites, licencias | Este plan | Hecho |
| F1 | Revisión QA del plan y del diseño | `QA_PLAN_REVIEW.md` | QA aprueba o se ajusta |
| F2 | Núcleo puro + tests | `logic/` + 4 suites | Tests verdes |
| F3 | Retrato vectorial por capas | `render/CatPortrait*` | Preview compila |
| F4 | Animaciones: reveal, breathing, blink, partículas, teaser | `CatRevealCard`, `CatTeaserCard` | Preview compila |
| F5 | Pantalla prototipo + previews + host debug | `CamadaPrototypeScreen`, `CamadaPreviews` | Build debug |
| F6 | Verificación: tests, APK, dispositivo (si sigue conectado), captura | `QA_REPORT.md` | QA firma |
| F7 | Documentación final, lecciones, commits por unidad | `LESSONS.md`, `docs/agent-lessons.md` | Cierre |

## 6. Criterios de aceptación

- [ ] `./gradlew :app:assembleDebug :app:testDebugUnitTest` en verde (tareas de una en una por RAM).
- [ ] Las 5 animaciones existen y están separadas por capas conmutables.
- [ ] `@Preview` de: pantalla completa claro/oscuro, gato revelado, teaser cerca/lejos, tier bajo, movimiento reducido e inspector de capas.
- [ ] Ningún asset `BLOCKED` se copia al repo ni al APK.
- [ ] Sin dependencias nuevas de runtime; sin `INTERNET`.
- [ ] Fallback de blur seleccionable y probado en lógica: API ≥ 31 nativo, API < 31 preblureado, gama baja → preblureado/velo.
- [ ] Ritmo 2/3 y rotación 4 con tests de borde (0, 3, 6, 14, 15, 99 partidas).
- [ ] Afinidad de patrones acotada 0..1, determinista y de solo lectura.
- [ ] Movimiento reducido: sin respiración, parpadeo ni partículas; el estado se comunica con opacidad y escala leve.
- [ ] Sin allocaciones de objetos por frame en el dibujo (paths, specs y partículas memorizados).
- [ ] Presupuesto: ΔAPK por código < 100 KB; sin bitmaps empaquetados.
- [ ] Prototipo abrible en el dispositivo por el host debug (si el dispositivo sigue conectado).

## 7. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| OOM de Gradle (RAM 7,5 GB) | Una tarea a la vez; parar daemons por PID; compilar solo lo necesario |
| Sin retratos con licencia | Retrato vectorial propio; `cats_manifest` intacto; provider inyectable |
| Preview no reproduce animaciones | Parámetros `previewProgress` y `LocalInspectionMode` para estados estáticos |
| Blur software caro en API < 31 | Tier + bitmap preblureado una sola vez (o velo) |
| El `@Preview` requiere `ui-tooling` en el IDE | Documentar; no añadir dependencia si no está en caché |
| Cambios en la UI no aprobados | Paquete aislado + host solo debug; producción intacta |
| Dispositivo ocupado/desconectado | Verificación de UI se declara no hecha, no se inventa |

## 8. Decisiones abiertas (no bloquean el prototipo)

1. **Ritmo:** el brief dice 2 cada 3; el código actual usa 1 cada 3. El prototipo adopta 2/3 parametrizado. ¿Se migra producción a 2/3?
2. **Retratos:** ¿se mantiene el estilo vectorial o se licencian ilustraciones definitivas?
3. **Integración:** ¿la camada reemplaza la pestaña Gatos completa o convive como sección “colección”?
4. **Capturas actuales:** las de `capturas/` son de `0.3.0-alpha` y no muestran Gatos. Se intentará capturar la UI real por ADB; si no, el análisis se hace desde el código.

## 9. Presupuesto de peso

| Elemento | Estimado |
|---|---|
| Código Kotlin de la camada | < 60 KB en APK (clases + R8) |
| Assets nuevos | 0 B (vectorial; bitmaps de blur generados en runtime) |
| Dependencias nuevas | 0 |
| Margen frente a 200 MB | > 186 MB |

Si en el futuro se empaquetan retratos preblureados: WebP ≤ 480 px, ≤ 40 KB por
gato y por variante, máximo 2 variantes (color + blur) → ≤ 880 KB para 11 gatos.
