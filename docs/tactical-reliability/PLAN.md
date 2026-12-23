# PLAN · Tactical Reliability Layer (TRL) para MDV Engine + Rusha

**Estado:** propuesta de investigación. No implementa nada, no modifica código y no se commitea
(lo revisa el usuario). Rama de trabajo: `feat/ecosystem-v4`.

**Método:** análisis estático de solo lectura del código Kotlin, tests, docs y del JAR del núcleo
(`app/libs/mdv-chess-core.jar`, inspeccionado con `javap`, sin fuente). **No se ejecutó Gradle ni
ningún test** (regla del encargo). Todas las cifras de tiempo, memoria y nodos son estimaciones de
orden de magnitud a validar con los experimentos de la §6; ninguna afirmación de rendimiento está
medida aquí.

---

## 1. Resumen ejecutivo y veredicto de viabilidad

La idea de una TRL es **viable, pero no como capa que "rescate" podas agresivas: hoy no hay tales
podas que rescatar.** MDV (`MdvSearch`) es un negamax alfa-beta con TT, aspiración,
quiescencia de capturas y extensión de jaque; **no tiene futility, SEE, delta pruning, null move
ni LMR** (verificado en `app/src/main/java/mdv/chess/app/engine/MdvSearch.kt:319-420`). Rusha
(`BotEngine`) es un negamax a profundidad fija **sin quiescencia** (`app/src/main/java/mdv/chess/app/ui/chess/BotEngine.kt:55-71`).
Por tanto, la hipótesis del usuario "antes de podar, investigar recursos tácticos" describe un
problema que MDV todavía no tiene; los falsos negativos tácticos reales vienen de otro sitio:
**horizonte de la quiescencia (solo capturas, sin jaques tranquilos), evaluación material+PST,
TT de clave de 32 bits sin verificación, ausencia de repetición/50 jugadas y Rusha sin quiescencia.**

**Veredicto: VIABLE CON ALCANCE ACOTADO.**

- **Sí** a una TRL *advisory* externa (Nivel 0), en un paquete propio `engine/trl/`, que anota y
  reordena candidatos, pide como máximo una búsqueda extra y **nunca cambia** `scoreCp`/`mateIn`
  de los motores.
- **Sí** a verificación acotada de mates (reutilizando `MateSolver` y añadiendo df-PN con tope de
  nodos) y a confianza basada en inestabilidad (reutilizando `SearchAuditSession`).
- **Sí** a inteligencia entre motores: la infraestructura híbrida ya existe
  (`HybridEngineCoordinator`, `EvaluationNormalizer`, `CandidateMerger`, `TacticalArbiter`),
  pero Rusha no aporta score (`.../hybrid/HybridEngineCoordinator.kt:86`) y el árbitro solo
  detecta mate en 1 (`.../hybrid/HybridEngine.kt:143-149`).
- **No, por ahora,** a TRL dentro del árbol de búsqueda decidiendo podas: exigiría tocar el camino
  caliente de `MdvSearch`, que ya asigna listas y un FEN por nodo (`MdvSearch.kt:185-186, 340, 351`),
  y no hay poda selectiva que justifique el coste.
- **No** a SAT/SMT en el APK (no hay solver instalado en esta máquina, no se añaden dependencias al
  runtime) ni a aprendizaje por refuerzo en dispositivo. Solo laboratorio.

**Riesgo principal:** duplicar lo que ya existe (`SearchAuditSession`, `TacticalArbiter`,
`MateSolver`, `SelfEnrichment`) y añadir latencia sin ganar fuerza. El plan lo evita con una regla:
cada submódulo debe reutilizar una pieza existente y demostrar mejora en el banco A/B/C/D antes de
integrarse.

---

## 2. Alcance, método y límites

Leído para este informe:

- Motores: `app/src/main/java/mdv/chess/app/engine/{MdvSearch,ChessEngine,EngineManager,EngineTypes,UciProtocol,UciChessEngine}.kt`
  y `engine/hybrid/{HybridEngine,HybridEngineCoordinator,EcosystemDefaults}.kt`.
- Rusha: `app/src/main/java/mdv/chess/app/ui/chess/BotEngine.kt` (adaptado por `RushaEngine`,
  `ChessEngine.kt:97-120`).
- Auditoría: `engine/audit/{SearchAudit,HardPositionCorpus,BlindSpotClusterer,BlindSpotRegistry,SelfEnrichment}.kt`.
- Tests: `app/src/test/java/mdv/chess/app/engine/**` y `app/src/test/java/mdv/chess/app/experiments/**`.
- Docs: `AGENTS.md`, `docs/{ARCHITECTURE,DECISIONS,STATUS,ECOSYSTEM_STATUS,agent-lessons,engine-log}.md`,
  `.opencode/skills/engine-dev/SKILL.md`.
- Núcleo: JAR de `app/libs/` (`javap` sobre `Position`, `Move`, `MoveGeneratorKt`).

Límites explícitos: sin Gradle no hay medidas de nodos, NPS ni latencia; sin dispositivo no hay
perfil de memoria real, térmica ni batería. Las referencias `archivo:línea` son la evidencia; las
estimaciones van marcadas como tales.

---

## 3. Hallazgos reales con evidencia

Severidad: **Alta** = puede cambiar la jugada elegida o romper el presupuesto; **Media** = pierde
fuerza/eficiencia de forma medible; **Baja** = higiene; **Informativo** = contexto o hipótesis
descartada.

### 3.1 MDV Engine (`MdvSearch.kt`)

| ID | Sev. | Hallazgo | Evidencia |
|---|---|---|---|
| MDV-01 | Alta | Evaluación estática = material + PST + par de alfiles. Sin seguridad del rey, amenazas, movilidad, estructura de peones ni peones pasados. El PST de rey es solo de medio juego, así que en finales empuja al rey a la octava. | `MdvSearch.kt:96-105, 118-137` |
| MDV-02 | Alta | Quiescencia solo con capturas/promociones si **no** hay jaque. No busca jaques tranquilos ni amenazas de mate; el stand-pat asume que la evaluación estática es cota inferior. Es el origen clásico de falso negativo táctico por horizonte. | `MdvSearch.kt:386-409` (filtro `400-402`, stand-pat `396-399`) |
| MDV-03 | Media | La quiescencia corta por `ply >= 40` y devuelve `evaluate(position)` **incluso si el bando está en jaque**: un score estático sin resolver la evasión. | `MdvSearch.kt:393-394` |
| MDV-04 | Media | No hay SEE. Ordena capturas con MVV-LVA propio y la quiescencia explora **todas** las capturas, incluidas las perdedoras (sin SEE ni delta pruning). El en passant se cae del filtro porque la casilla destino está vacía y no hay promoción. | `MdvSearch.kt:422-427`, `400-402` (compárese con `433`, donde sí se comprueba `move.enPassant`) |
| MDV-05 | Informativo | **No existen futility, delta pruning, SEE pruning, null move ni LMR.** Pruning real: corte TT, corte beta y quiescencia a profundidad 0. La hipótesis "podas que eliminan continuaciones" no aplica hoy a MDV. | `MdvSearch.kt:319-384` (TT `330-338`, beta `359-369`, qsearch `326`) |
| MDV-06 | Media | Extensión de jaque de +1 en todos los nodos en jaque hasta `ply < 32`; sin límite de doble extensión ni extensión dentro de la quiescencia. Líneas de jaques perpetuos pueden inflar el árbol. | `MdvSearch.kt:344-348` |
| MDV-07 | Alta | La clave de la TT es `position.hashCode() * 31 + turno`. En el núcleo, `Position.hashCode()` es `fen().hashCode()`: incluye contador de medio movimiento y número de jugada, así que dos caminos a la misma posición casi nunca comparten entrada, y se construye un String FEN **por nodo**. Además la clave tiene ~32 bits efectivos y la TT no verifica la posición: con ~10⁶ entradas la probabilidad de colisión por cumpleaños es de orden 10². | `MdvSearch.kt:185-186`; JAR `mdv.chess.core.Position.hashCode` (javap); `Position` expone `halfmoveClock`/`fullmoveNumber` |
| MDV-08 | Media-Alta | Los scores de mate se guardan y recuperan de la TT sin ajuste por ply. Un `-MATE + ply` almacenado en un nodo profundo se devuelve tal cual en otro ply, con distancia de mate incorrecta. | `MdvSearch.kt:332-338, 342, 376` |
| MDV-09 | Media | TT sin envejecimiento ni tope: `HashMap` que siempre sobrescribe y se descarta al acabar cada búsqueda (una instancia nueva por `search`). No hay memoria entre jugadas de la partida. | `MdvSearch.kt:153, 169, 376` |
| MDV-10 | Alta | No hay detección de repetición, regla de 50 jugadas ni score de tablas en la búsqueda; el núcleo sí expone `halfmoveClock`, pero no se usa. En partida puede repetir o entrar en tablas perdiendo. | grep sin coincidencias de `halfmove/repetition/fifty` en `MdvSearch.kt`; `Position.getHalfmoveClock` (javap) |
| MDV-11 | Media | Con MultiPV > 1 el root no eleva alfa y la aspiración se desactiva: cada jugada raíz se busca a ventana completa. La partida usa `multiPv = 3`. | `MdvSearch.kt:203-210, 256-262`; `PlaySection.kt:415-418` |
| MDV-12 | Media | `SearchLimits.nodes` no se usa: `shouldAbort` solo mira cancelación y tiempo. El contrato de `EngineTypes` promete nodos. | `MdvSearch.kt:179-183`; `EngineTypes.kt:14-20` |
| MDV-13 | Baja-Media | `pvTable` no se limpia entre iteraciones; si una rama no se visita en la iteración nueva, `extractPv` puede leer entradas viejas y publicar una PV que no corresponde al score actual. | `MdvSearch.kt:172, 378-382, 441-451` |
| MDV-14 | Media | Camino caliente con asignaciones: un String FEN por nodo (clave TT), `legalMoves` como lista, `sortedByDescending` por nodo y filtros en quiescencia. En móvil esto pesa más que la poda. | `MdvSearch.kt:185-186, 340, 351, 400-402, 429-439` |
| MDV-15 | Informativo | La evaluación es relativa al lado que mueve y sin bono de tempo; un sacrificio cuyo rédito llega tras jugadas tranquilas no se ve si cae fuera del horizonte. | `MdvSearch.kt:117-137` |

### 3.2 Rusha (`BotEngine.kt`)

| ID | Sev. | Hallazgo | Evidencia |
|---|---|---|---|
| RUSHA-01 | Alta | Sin quiescencia: a profundidad 0 evalúa en mitad de un intercambio. Es el mayor generador de falsos positivos/negativos tácticos entre los dos motores. | `BotEngine.kt:55-71` (`depth == 0` en `56`) |
| RUSHA-02 | Alta | Sin TT, sin killers/history; orden solo captura/promoción binaria. La poda alfa-beta es mucho menos efectiva. | `BotEngine.kt:48-53, 55-71` |
| RUSHA-03 | Media | Lee el reloj del sistema en cada nodo y no respeta un presupuesto de nodos. | `BotEngine.kt:61` |
| RUSHA-04 | Media | Sin repetición, 50 jugadas, tablas ni extensión de jaque; mate codificado como `-MATE - depth`, distinto de la convención de MDV. | `BotEngine.kt:55-71`; `MdvSearch.kt:16, 342` |
| RUSHA-05 | Alta | No es interrumpible dentro de la búsqueda: la cancelación solo se comprueba antes de publicar. En el híbrido su resultado se descarta al vencer el deadline, pero el hilo sigue hasta que el presupuesto de Rusha termina. | `ChessEngine.kt:105-118`; confirmado en `docs/ECOSYSTEM_STATUS.md:22,31` |
| RUSHA-06 | Media | Evaluación material + centralización cruda, sin seguridad del rey ni estructura. | `BotEngine.kt:74-94` |

### 3.3 Híbrido y coordinación

| ID | Sev. | Hallazgo | Evidencia |
|---|---|---|---|
| HYB-01 | Alta | Rusha entra siempre con `wdl = 0.5` y sin score. Si la mejor línea de MDV es negativa (wdl < 0.5), una jugada arbitraria de Rusha queda por delante en la fusión. Es un falso positivo de ranking. | `HybridEngineCoordinator.kt:86`; `HybridEngine.kt:75-80` |
| HYB-02 | Alta | El árbitro táctico solo comprueba "permite mate en 1". No detecta mate en 2, pieza colgada ni pérdida material forzada. | `HybridEngine.kt:143-149` |
| HYB-03 | Media | La identidad de la promoción se pierde en la deduplicación `uci.take(4)` (fusión, clave del mapa de mejores y resolución legal). `e7e8q` y `e7e8n` colapsan; el árbitro puede evaluar una promoción distinta de la candidata. | `HybridEngine.kt:79, 117-118, 144`; `HybridEngineCoordinator.kt:56` |
| HYB-04 | Media | La rama de extensión por brecha WDL está muerta: exige `rawCp` de ambos motores y Rusha nunca lo aporta. La única extensión real es "MDV reporta mate". | `HybridEngineCoordinator.kt:158-165` |
| HYB-05 | Media | La normalización WDL es logística sin calibrar (escala 400 cp para ambos motores). | `HybridEngine.kt:41-65`; `docs/ECOSYSTEM_STATUS.md:22` |
| HYB-06 | Baja | La extensión táctica es solo para MDV, una vez y con tope del 35 % del presupuesto. | `HybridEngineCoordinator.kt:134-145`; `EcosystemDefaults.kt:10` |

### 3.4 Auditoría y confianza existentes

| ID | Sev. | Hallazgo | Evidencia |
|---|---|---|---|
| AUD-01 | Media | `SearchAuditSession` solo marca saltos de score ≥ umbral y cambios de mate entre profundidades consecutivas. No mira cambio de mejor jugada sin salto, divergencia de PV, ni inconsistencia TT. Es el germen real de la "detección de anomalías tácticas". | `SearchAudit.kt:114-140` |
| AUD-02 | Baja | `deltaBucket` devuelve `"250-499"` para un salto menor de 250 (posible en un `MATE_FLIP`), etiquetando mal el rasgo. | `SearchAudit.kt:167-172` |
| AUD-03 | Media | El registro de puntos ciegos es en memoria y está acotado a 100; la persistencia en `cat_memory` guarda rasgos, no la posición ni la verificación. | `BlindSpotRegistry.kt:9-25`; `PlaySection.kt:425-433` |
| AUD-04 | Baja | La auditoría corre solo en el turno del bot; las jugadas del humano no generan señal. | `PlaySection.kt:406-436` |

### 3.5 Núcleo (`mdv-chess-core.jar`, sin fuente)

| ID | Sev. | Hallazgo | Evidencia |
|---|---|---|---|
| CORE-01 | Informativo | El núcleo expone `legalMoves`, `makeMove`, `isInCheck`, `isCheckmate`, `isStalemate`, `isAttacked(position, square, byWhite)` y `kingSquare`. **No hay SEE ni mapa de amenazas**; el tablero es `char[64]` y las jugadas son listas. `isAttacked` es el único gancho táctico listo para la TRL. | `javap` de `MoveGeneratorKt` y `Position`; uso de `kingSquare` en `ChessBoard.kt:111` |
| CORE-02 | Informativo | `Position.hashCode()` delega en `fen().hashCode()`. Es la causa raíz de MDV-07. | `javap -c mdv.chess.core.Position` |
| CORE-03 | Informativo | No hay fuente del núcleo en el repo: cualquier límite táctico de la TRL debe construirse sobre esta API pública o duplicar generación de jugadas. | `app/libs/mdv-chess-core.jar` |
| CORE-04 | Informativo | **No existe Zobrist en el motor**: la TT de MDV usa `fen().hashCode()`. Lo que existe es `CanonicalPosition.ZOBRIST_VERSION` y una columna `zobrist_hash` nullable en la BD, documentada como índice rápido que "nunca se inventa". Cualquier checksum de la TRL debe crear su propia clave (EPD canónico + 64 bits), no reutilizar una Zobrist inexistente. | `LearningCore.kt:5-8`; `docs/DECISIONS.md:55-56`; `MdvSearch.kt:185-186` |

### 3.6 Hipótesis del usuario que el código no sostiene (hoy)

- **"Podas que eliminan continuaciones importantes (futility, SEE, delta, null move, LMR)."**
  Ninguna está implementada en MDV ni en Rusha. Evidencia: `MdvSearch.kt:319-384` y
  `BotEngine.kt:55-71`; no hay referencias a esas técnicas en el código.
- **"Zugzwang por null move."** No hay null move. El pariente real es el stand-pat de la
  quiescencia (`MdvSearch.kt:396-399`), que en finales de zugzwang puede sobreestimar. Si una
  fase futura añade null move, habrá que prohibirlo en posiciones de zugzwang.
- **"Reducciones que no se recuperan."** No hay LMR. La aspiración sí se recupera con
  re-búsqueda a ventana completa (`MdvSearch.kt:211-218`); la única "reducción" no recuperada es
  el corte por tiempo de Rusha, que descarta la iteración parcial (`BotEngine.kt:42-43`).
- **"Errores de SEE."** No hay SEE que pueda equivocarse; el problema es su ausencia (MDV-04).

### 3.7 Vacíos de test observados

Leídos `MdvSearchTest.kt`, `RushaEngineTest.kt`, `HybridEngineTest.kt`, `HybridEngineIntegrationTest.kt`
y `SearchAuditTest.kt`: no hay tests de repetición/50 jugadas, de en passant en quiescencia, de
distancia de mate en TT, de colisiones TT, de identidad de promoción en el híbrido ni de mate en 2
en el árbitro. Son los primeros tests que la TRL debería traer.

---

## 4. Arquitectura propuesta de la TRL

### 4.1 Principios e invariantes

1. **Advisory, nunca mutante:** la TRL no escribe en la TT, no cambia `scoreCp`/`mateIn` y no
   altera el `Position` de los motores. Solo añade anotaciones y puede pedir una búsqueda extra.
2. **Determinista:** mismos inputs y mismo presupuesto → mismo veredicto (sin aleatoriedad, sin reloj
   en las reglas; el reloj solo recorta).
3. **Acotada:** cada bucle tiene tope de nodos, posiciones, profundidad y tiempo; el peor caso está
   declarado, no emergente.
4. **Cancelable:** predicado cooperativo `() -> Boolean` comprobado cada ≤256 nodos/posiciones; al
   cancelar devuelve resultado parcial `complete = false`, nunca lanza.
5. **Sin dependencias nuevas:** Kotlin/JVM estándar, núcleo y motores existentes.
6. **Reutilizar antes que duplicar:** inestabilidad envuelve `SearchAuditSession`; verificación de
   mate usa `MateSolver`; ranking híbrido usa `TacticalArbiter`; confianza usa la escala de
   `PatternAnalyzer` cuando aplique.
7. **Separación online/offline:** el APK solo lleva reglas deterministas y acotadas; fuzzing,
   tuning evolutivo, SAT/SMT, análisis de trazas y RL viven en `app/src/test/` o fuera del repo.

### 4.2 Diagrama y contratos comunes

```
MDV Engine ──┐
             ├── Hybrid Coordinator ── TRL (advisory) ── Híbrido final
Rusha ───────┘                            │
                                          ├─ Threat Analysis      (posición/candidata)
                                          ├─ Search Verification  (profundidad/df-PN)
                                          ├─ Tactical Instability (trazas de iteraciones)
                                          └─ Confidence Assessment (decisión)
```

Propuesta de tipos (pseudo-Kotlin, **no implementado**; vivirían en `engine/trl/TrlTypes.kt`):

```kotlin
data class TrlBudget(
    val timeMs: Long,               // techo duro heredado del coordinador
    val maxNodes: Long = 20_000,     // nodos propios (df-PN/Threat); MdvSearch ignora nodes (MDV-12)
    val maxDepth: Int = 8,           // profundidad absoluta de verificación
    val maxTtEntries: Int = 16_384,  // TT de prueba de df-PN
    val maxMateDistance: Int = 3,    // mate en N: profundización por distancia
    val maxPositions: Int = 64,      // expansiones de Threat Analysis
)

data class TrlRequest(
    val fen: String,
    val candidates: List<HybridCandidate>, // ya normalizados por EvaluationNormalizer
    val iterations: List<SearchInfo>,      // lo que el motor ya emitió
    val budget: TrlBudget,
    val cancelled: () -> Boolean,
)

data class TrlVerdict(
    val annotated: List<AnnotatedCandidate>, // confianza por candidata, sin tocar sus scores
    val extraSearch: ExtraSearchRequest?,     // como máximo una
    val elapsedMs: Long,
    val complete: Boolean,
)
```

Semántica de cancelación: `cancelled()` se consulta antes de cada posición/nodo; si es cierto se
devuelve lo calculado con `complete = false`; la decisión pasa a `UNKNOWN` como mucho. Un módulo
nunca puede exceder `budget.timeMs` más la duración de una llamada al núcleo (una generación de
jugadas legales).

### 4.3 Submódulo 1 · Threat Analysis

**Propósito:** detectar recursos tácticos que la evaluación estática no ve (la hipótesis del
usuario), sin convertirse en un segundo motor.

- **Entrada:** `Position`, candidata UCI opcional, `maxPlies = 2` (nuestra jugada, respuesta rival,
  nuestra réplica), `TrlBudget`.
- **Salida:** `ThreatReport(checks, mateThreats, hanging, pins, forks, worstCaptureLine,
  threatScore 0..100, complete)`. `threatScore` es una escala **propia** de amenazas, explícitamente
  separada de la evaluación del motor; se usa para priorizar, no para sumar cp.
- **Métodos:** sobre `legalMoves`, `makeMove`, `isInCheck`, `isCheckmate`, `isAttacked` y
  `kingSquare` del núcleo: jaques disponibles, amenazas de mate en 1 del rival, piezas atacadas sin
  defensor o con defensor de menor valor, clavadas absolutas/relativas por alineación rey-pieza,
  ataques dobles, secuencias de captura acotadas (estimación tipo SEE con valores de MDV).
- **Presupuesto:** ≤64 posiciones expandidas, profundidad ≤2 plies, ≤10 ms estimados en JVM. Memoria
  <100 KB (listas cortas).
- **Límites:** no resuelve finales, no busca mates, no sustituye a la quiescencia. Si no llega, deja
  `complete = false`.

### 4.4 Submódulo 2 · Search Verification

**Propósito:** confirmar o refutar una línea concreta antes de confiar en ella.

- **Entrada:** FEN raíz, candidata UCI, `scoreCp`/`mateIn` declarados, profundidad declarada, `TrlBudget`.
- **Salida:** `VerificationResult(uci, verdict ∈ {CONFIRMED, REFUTED, UNKNOWN}, refutationPv,
  verifiedCp, verifiedMateIn, depthReached, nodes, elapsedMs, reason)`.
- **Posición de re-búsqueda:** se aplica la candidata en la raíz (`after = makeMove(root, c)`); si no
  es legal, `REFUTED` con motivo `illegal`. La verificación se hace desde `after`, no desde la raíz.
- **Signo:** el score que devuelve `MdvSearch` desde `after` es del rival que mueve; se invierte:
  `verifiedCp = -score` (y `verifiedMateIn = -mateIn`), siempre en perspectiva del bando que movía
  en la raíz original.
- **Métodos:**
  1. Re-búsqueda **independiente** desde `after` con una instancia limpia de `MdvSearch` (TT nueva
     por búsqueda, como ya ocurre en `MdvSearch.kt:153`), ventana completa,
     `verifyDepth = min(profundidadDeclarada + 1, 7)` y presupuesto de tiempo.
  2. **CONFIRMED** si `verifiedCp >= scoreCpDeclarado - 100` y ninguna respuesta del rival da mate
     en 1 (ni mate en 2 si se pidió esa verificación). **REFUTED** si
     `verifiedCp < scoreCpDeclarado - 100` o hay mate forzado contra la candidata dentro del
     presupuesto. **UNKNOWN** en el resto (incluido presupuesto agotado).
  3. Si la candidata declara mate: `MateSolver.hasForcedMate(after, atacante, plies = 2*mateIn - 1)`
     con `atacante` = bando que movió (el que **no** mueve en `after`), o df-PN acotado (ver §4.4.1);
     una prueba certifica, la ausencia de prueba no refuta. Nota: `MateSolver` vive hoy en
     `ui/chess/`; si la TRL va en `engine/`, hay que moverlo o envolverlo (decisión pendiente, §12).
- **Presupuesto:** una candidata a la vez; ≤25 % del presupuesto restante y tope de 250 ms en móvil
  (2 s en JVM). `maxNodes` aplica solo a los bucles propios (df-PN/Threat): `MdvSearch` ignora
  `SearchLimits.nodes` (MDV-12), así que la re-búsqueda se acota con tiempo + cancelación;
  implementar el tope de nodos sería un cambio de motor fuera de esta fase. Los `nodes` de la
  re-búsqueda se registran como métrica.

#### 4.4.1 df-PN (Proof-Number Search en profundidad)

Variante ligera de PNS, estándar en solvers de mate de Shogi: no materializa todo el árbol de números
de prueba; guarda solo la ruta actual y una TT acotada de `(posición → pn, dn, mejor jugada,
distancia de mate, generación)`.

- **OR/AND:** atacante mueve = OR (`pn = min hijos`, `dn = suma hijos`); defensor mueve = AND
  (`pn = suma hijos`, `dn = min hijos`). Contadores saturados para no desbordar.
- **Terminales:** jaque mate del defensor → probado (`pn = 0`, `dn = ∞`); ahogado o sin jugadas sin
  jaque → refutado; rey del atacante en mate (posición ilegal) → refutado.
- **Umbrales de prueba/refutación:** cada iteración expande el hijo más prometedor mientras
  `pn < pnThreshold` (OR) o `dn < dnThreshold` (AND); los umbrales vienen del padre y se recalculan
  por iteración.
- **TT de prueba (layout fijo, 32 B/entrada):** clave `long` = hash de 64 bits del EPD canónico de
  4 campos (el turno ya está en el EPD; sin campo extra) + `checksum` independiente de 32 bits;
  `pn`/`dn` saturados; `move` (2 B), `distance` (1 B), `generation` (1 B), `bound` (1 B) y padding.
  16 384 entradas × 32 B = **512 KB**. La FEN completa no se guarda en release; si un build de debug
  la compara, usa una tabla aparte (~2,5 MB) que no cuenta en el presupuesto de 1 MB. Una prueba de
  mate se certifica reproduciendo su PV con `MateSolver` antes de emitir `CONFIRMED`, para que una
  colisión de TT no pueda producir un falso mate. La TT de MDV **no** se reutiliza: es privada y usa
  FEN con contadores (`MdvSearch.kt:169,185-186`).
- **Distancia de mate:** profundización iterativa sobre la distancia (mate en 1, 2, 3…); la TT guarda
  la distancia y una prueba a distancia menor poda las mayores (mate distance pruning). Tope 5 plies
  (mate en 3).
- **Presupuesto y cancelación:** ≤20 000 nodos, ≤100 ms móvil (1 s JVM), `cancelled()` cada 256
  nodos; al agotar → `UNKNOWN` con `pn`/`dn` actuales.
- **Soundness:** una prueba es una prueba; cortar por presupuesto o refutar solo dice "sin mate
  forzado dentro de la distancia explorada", no que la posición no sea ganadora.
- **Límites:** la verificación es a profundidad acotada: `CONFIRMED` significa "no refutado dentro
  del presupuesto", no verdad matemática, salvo el caso de mate demostrado por `MateSolver`/df-PN.

### 4.5 Submódulo 3 · Tactical Instability

**Propósito:** medir cuánto se mueve la evaluación con la profundidad y convertir eso en señal para
decidir dónde merece la pena profundizar (línea A).

- **Entrada:** la lista de `SearchInfo` ya emitida por el motor (profundidad, score, mate, mejor
  jugada, PV).
- **Salida:** `InstabilityReport(maxJumpCp, mateFlips, bestMoveChanges, pvPrefixDivergence,
  scoreSlope, oscillation, instability 0..1, features, anomalies)`.
- **Métodos:** reutiliza `SearchAuditSession.compare` y sus `features` para salto/mate; añade cambio
  de mejor jugada sin salto, cambio de signo, divergencia del prefijo de PV entre profundidades,
  oscilación (sube-baja-sube) y pendiente. `instability` es una media normalizada documentada.
- **Presupuesto:** O(iteraciones) ≤16 guardadas; <1 ms; memoria <10 KB.
- **Límites:** solo puede ver lo que el motor publicó; con una sola iteración devuelve
  `instability = 0` y `UNKNOWN`.

### 4.6 Submódulo 4 · Confidence Assessment

**Propósito:** decidir qué hacer con la evidencia: aceptar, verificar más, bajar el ranking o
rechazar. Es el único módulo que "decide", y decide sobre ranking, no sobre evaluación.

- **Entrada:** `ThreatReport`, `VerificationResult`, `InstabilityReport`, WDL del motor, fuente
  (MDV/Rusha), presupuesto consumido.
- **Salida:** `ConfidenceReport(uci, level ∈ {HIGH, MEDIUM, LOW, UNKNOWN}, score 0..1,
  action ∈ {ACCEPT, VERIFY_MORE, DOWNRANK, REJECT}, reasons, requestedBudgetMs)`.
- **Reglas deterministas (borrador):** `REJECT` solo con motivo demostrado (permite mate en 1/2
  verificado o pierde la dama forzado); `VERIFY_MORE` si `instability ≥ umbral` y queda presupuesto;
  `DOWNRANK` si amenazas altas sin verificación; `ACCEPT` si verificación confirmada y sin amenazas;
  `UNKNOWN` si no hay datos suficientes.
- **Presupuesto:** O(1), <0.1 ms, <10 KB. `requestedBudgetMs` se acota con
  `ARBITER_MAX_EXTENSION_RATIO` (35 %) y el restante real.

### 4.7 Puntos de enganche reales y datos disponibles

| Punto | Dónde | Qué decide la TRL | Datos que ya existen | Coste |
|---|---|---|---|---|
| P1 | `HybridEngineCoordinator` tras `CandidateMerger.merge` y antes de `TacticalArbiter.rank` (`HybridEngineCoordinator.kt:146-147`) | Anotar/ordenar candidatas; pedir una verificación | Lista de `HybridCandidate` (uci, wdl, mateIn, depth, rawCp), FEN | Bajo: una búsqueda extra acotada |
| P2 | `PlaySection` antes de `CatMoveChooser.choose` (`PlaySection.kt:444-449`) | Vetar la alternativa "blunder" del gato si la TRL la refuta | `SearchInfo` MultiPV 3 ya calculado | Bajo: solo si hay presupuesto |
| P3 | `MdvSearch.negamax` antes de aceptar un corte TT (`MdvSearch.kt:330-338`) | (Nivel 1, futuro) re-verificar entradas sospechosas | TT privada, no expuesta | Alto: toca el hot path |
| P4 | `MdvSearch.quiesce` antes del stand-pat (`MdvSearch.kt:396-399`) | (Nivel 1, futuro) comprobar jaques/mate antes de aceptar la cota estática | sin SEE ni attack map | Alto |
| P5 | `EcosystemDefaults` | Umbrales de confianza, presupuesto y topes | Ya centraliza `DEFAULT_TUNABLE` (`EcosystemDefaults.kt:7-45`) | Nulo |

**Conclusión de enganche:** hoy el único punto realista sin tocar motores es **P1/P2**; P3/P4
requieren cambios en `MdvSearch` y quedan fuera de esta fase. La TT no es accesible desde fuera
(es un campo privado de `Searcher`, `MdvSearch.kt:169`), así que "usar la TT" en la TRL exige
exponerla, es decir, tocar el motor.

### 4.8 Qué va al APK y qué se queda en laboratorio

| Online (APK) | Offline (test/laboratorio, nunca empaquetado) |
|---|---|
| Threat Analysis acotado | Fuzzing del motor y del parser PGN |
| df-PN acotado y `MateSolver` | PNS clásico, SAT/SMT (requieren solver o más memoria; no hay ninguno instalado) |
| Instability/Confidence | Tuning evolutivo de parámetros |
| Scheduler de presupuesto | Análisis de trazas y calibración de umbrales |
| Desacuerdo entre motores | Entrenamiento RL/imitación |

---

## 5. Coste de memoria y latencia en un móvil de 4 GB

La app **no declara `largeHeap`** (`app/src/main/AndroidManifest.xml:1-28`), así que el heap típico
ronda 192–256 MB. Estimaciones (a validar en dispositivo):

| Componente | Memoria estimada | Latencia estimada | Nota |
|---|---|---|---|
| TT actual de MDV (`HashMap<Long, TTEntry>`) | 60–100 B/entrada → 60–100 MB por 1 M entradas | Nodos/seg. limitados por asignación FEN por nodo | A d7 puede acercarse al límite del heap; es el mayor riesgo de OOM |
| Threat Analysis | <100 KB | ≤10 ms | Listas cortas, profundidad 2 |
| Search Verification | ≈0,5 MB (TT df-PN 16 384 × 32 B) + ruta | ≤250 ms móvil por candidata | Solo si queda presupuesto |
| Tactical Instability | <10 KB | <1 ms | O(iteraciones) |
| Confidence | <10 KB | <0.1 ms | O(1) |
| df-PN (TT 16 384 × 32 B + ruta) | ≈0,5 MB + ruta <10 KB | Depende de la posición; tope 100 ms móvil | Se cancela por presupuesto; sustituye a PNS en el APK |
| PNS clásico (20 000 nodos, laboratorio) | ≈2 MB | Depende de la posición | Solo baseline offline |
| SAT/SMT offline | 100 MB+ por fórmula | Minutos/horas | Nunca en el APK |

**Presupuesto objetivo de la TRL:** ≤15 % del tiempo de la jugada y p95 añadido ≤200 ms en móvil;
un 25 % puntual solo para verificación con re-búsqueda. El coordinador ya tiene la maquinaria de
deadline y gracia (`HybridEngineCoordinator.kt:105-131`), así que la TRL debe colgar de ella, no
crear su propio reloj.

---

## 6. Plan por fases y experimentos medibles A/B/C/D

### 6.1 Corpus y verdad de referencia

- **Corpus:** `app/src/main/assets/puzzles/lichess_puzzles.csv` (140 filas: 60 `mateIn1`, 40
  `mateIn2`, 19 `fork`, 7 `deflection`, 6 `skewer`, 5 `hangingPiece`, 5 `discoveredAttack`, 4 `pin`)
  + `PuzzleLibrary` (16 curadas, `PuzzleLibrary.kt:32-58`; `docs/STATUS.md:35` dice 17 porque
  cuenta también la declaración `data class ChessPuzzle(`) + `hard_positions.tsv` (2).
  Tras filtrar posiciones ilegales como hacen los experimentos existentes (`EngineZooExperimentTest.kt:185-198`),
  quedan del orden de 155.
- **Normalización del corpus Lichess:** el FEN de la fila es la posición *antes* del movimiento
  `setup` del rival. Antes de medir se aplica `setup` validando que está en `legalMoves`; si no,
  la fila se descarta. La posición medida es la resultante y la solución esperada es `line.first()`
  (no el `setup`). Los puzzles curados ya están en el turno del jugador y no llevan `setup`.
- **Canario del turno inicial:** tras `setup` se asserta que la solución `line.first()` es legal en
  la posición resultante y se registra el turno (w/b); un `setup` ilegal o una solución ilegal
  invalidan la fila. Esto evita medir la jugada del rival como si fuera la solución.
- **Verdad 1 (táctica):** `line.first()` sobre la posición normalizada (o `solution` en las curadas).
- **Verdad 2 (evaluación):** búsqueda profunda de referencia. En esta máquina **hay Stockfish local**
  (ruta documentada por los experimentos, `EngineZooExperimentTest.kt:30-35`); no entra al repo ni al APK.
  Sin dispositivo, esta es la única "verdad" disponible.
- **Repeticiones:** 3 corridas por celda, se descarta la primera (JIT), como pide el skill
  (`.opencode/skills/engine-dev/SKILL.md:40-44`).

### 6.2 Brazos del banco

| Brazo | Motor(es) | Ranking | TRL | Factor que cambia respecto al brazo anterior |
|---|---|---|---|---|
| **A** | MDV solo | — | No | Ancla |
| **B** | Rusha solo | — | No | Motor (MDV → Rusha) |
| **C** | MDV + Rusha | WDL actual (`TacticalArbiter`) | No | Fusión + árbitro WDL |
| **D** | MDV + Rusha | WDL actual + TRL | Sí | TRL sobre C |

Diseño factorial explícito: el efecto del motor es A vs B; el del híbrido, A/B vs C; el de la TRL,
**C vs D**. F0 corre A/B/C (sin TRL) y D entra en F1. Notación equivalente por fases: C₀ = C sin TRL,
C₁ = D = C₀ + TRL.

Mismo presupuesto por brazo (p. ej. 400 ms y 800 ms; y profundidad fija 5 como control).

### 6.3 Métricas

- `solveRate`: soluciones encontradas / total.
- `blunderRate`: fracción de jugadas elegidas que permiten mate en 1/2 o pierden ≥300 cp según la
  referencia profunda.
- `decisionRegret`: score de referencia de la elegida − score de la mejor.
- Falsos positivos/negativos de la TRL: marca de "peligrosa" vs. error real.
- `nodes`, `timeMs`, latencia p50/p95, `budgetUtilization`.
- `Elo` (solo con Stockfish local): margen del 95 % ≈ ±681/√n partidas con p = 0.5
  (`1,96·400/ln10·√(1/(n·0,25))`). Es decir ±124 con 30 (baseline 1577 ±124, `docs/engine-log.md:14`)
  y ±30 solo con ≈500. **+30 Elo no es resoluble con 30 partidas**: el cálculo de potencia se
  declara antes de usar Elo como criterio.
- Memoria: en JVM `Runtime` antes/después y entradas ocupadas de la TT de prueba de df-PN; en
  dispositivo `dumpsys meminfo` (pendiente).

### 6.4 Fases

| Fase | Alcance | Experimento | Criterio conservar | Criterio descartar |
|---|---|---|---|---|
| **F0** | Arnés de banco + etiquetas + canarios + baseline A/B/C (D entra en F1) | Correr corpus a 400/800 ms y d5 | Tabla reproducible con solveRate/blunderRate/nodos | Si el corpus no distingue brazos, ampliar antes de seguir |
| **F1** | Instability + Confidence v0 (sin búsqueda extra) | C vs D (A/B como anclas) | `blunderRate` −20 % relativo o `solveRate` +≥3 posiciones a igual tiempo; p95 ≤ presupuesto | Sin mejora reproducible o p95 fuera de presupuesto |
| **F2a** | Árbitro de mate en 1/2 **sin df-PN** (veto de mate en 1 y detección de mate en 2 en la evasión) | C vs D sobre posiciones con mate en 1/2 | 0 falsos negativos de mate en 1; `blunderRate` −10 % con ≤50 ms extra | Si descarta jugadas que la referencia profunda considera mejores (falsos positivos) o sin ganancia |
| **F2b** | **df-PN** vs `MateSolver` sobre los 100 puzzles de mate | Medir cobertura, soundness, ms y memoria de la TT | 0 falsos mates (prueba certificada); cobertura ≥ `MateSolver`; mediana ≤50 ms; TT ≤512 KB | Cualquier falso mate, cobertura menor o sin ventaja de tiempo |
| **F3** | Threat Analysis (piezas colgadas, clavadas, ataques dobles) | A/B/C/D | `blunderRate` −10 % sin más nodos totales | Si duplica lo que ya detecta la quiescencia |
| **F4** | Asignación adaptativa de esfuerzo (línea A) | A/B/C/D | `solveRate` +≥3 con el mismo tiempo medio; menos nodos para igual resultado | Si solo gasta más tiempo para lo mismo |
| **F5** | Tuning evolutivo offline (línea D) | Validación cruzada 70/30 del corpus (+ Elo opcional con potencia declarada) | Mejora held-out ≥3 posiciones sin empeorar nodos | Sobreajuste (sin mejora held-out) o peor eficiencia |
| **F6** | Investigación: SAT/SMT, RL, información mutua | Solo laboratorio | Resultado documentado, no producto | Sin solver disponible o sin señal |

La puerta de F5 no usa Elo: +30 Elo con 30 partidas es indistinguible del ruido (±124); para usarlo
harían falta ≈500 partidas (§6.3). Se decide con el held-out de posiciones.

Regla de oro del repo: un cambio → una medición → una decisión
(`.opencode/skills/engine-dev/SKILL.md:15-18`). Ninguna fase encadena dos cambios.

---

## 7. Líneas de investigación A–E del usuario

> No confundir con los brazos A/B/C/D de la §6: aquí A–E son líneas de investigación.

### A. Asignación adaptativa del esfuerzo de búsqueda

- **Idea:** identificar dónde merece la pena profundizar y dónde no.
- **Viable en este repo:** **sí**. Ya existen aspiración (`MdvSearch.kt:203-218`), extensión de
  jaque (`344-348`), presupuesto 60/40 (`SearchBudgetManager`, `HybridEngine.kt:85-104`) y una
  extensión única del híbrido (`HybridEngineCoordinator.kt:134-145`). Falta una señal de dificultad.
- **Mecanismo existente que la cubre parcialmente:** `SearchAuditSession` detecta inestabilidad
  (`SearchAudit.kt:114-140`), pero no se usa para reasignar presupuesto.
- **Submódulo TRL:** Tactical Instability → Confidence (pide `VERIFY_MORE`).
- **Coste:** memoria nula; latencia acotada por el presupuesto restante (una re-búsqueda como máximo).
- **Experimento:** brazo A vs. A+adaptativo a tiempo fijo (400 ms): ¿resuelve más con el mismo tiempo?
- **Métrica:** `solveRate`, `decisionRegret`, `nodes`, p95.
- **Prioridad:** **P0** (barato, medible y sin tocar motores).

### B. Tactical Anomaly Detection

- **Idea:** detectar posiciones donde las evaluaciones se comportan de forma inesperada, como en
  ciberseguridad.
- **Viable en este repo:** **sí**, es la línea más madura. Ya existen `SearchAuditSession`,
  `BlindSpotClusterer`, `BlindSpotRegistry`, `HardPositionCorpus` y el experimento del zoo
  (`EngineZooExperimentTest.kt`).
- **Mecanismo existente:** auditoría de saltos de score y cambios de mate; agrupación Jaccard;
  registro acotado.
- **Submódulo TRL:** Tactical Instability (envolver, no duplicar).
- **Coste:** <1 ms y <10 KB por búsqueda; el zoo offline usa Stockfish local.
- **Experimento:** etiquetar con la referencia profunda qué posiciones esconden error táctico y medir
  la detección a partir de la señal de inestabilidad (precisión/recall/AUC), más falsos positivos en
  posiciones estables.
- **Métrica:** AUC, precisión, recall, tasa de falsas alarmas, nodos de la verificación disparada.
- **Prioridad:** **P0**.

### C. Formal Tactical Verification (df-PN, PNS, SAT/SMT)

- **Idea:** demostrar mates y posiciones tácticas concretas.
- **Viable en este repo:** **parcial**. df-PN/PNS sí: Kotlin puro sobre `legalMoves`/`isCheckmate`,
  acotado y testeable. SAT/SMT **no** para el APK: no hay solver instalado (comprobado: `z3`,
  `cvc5`, `minisat` y `glucose` ausentes), no se añaden dependencias al runtime y el núcleo no
  expone bitboards; sería una herramienta de laboratorio, nunca empaquetada.
- **Mecanismo existente:** `MateSolver` (fuerza de mate con memo, `ui/chess/MateSolver.kt:11-41`)
  ya valida puzzles; df-PN lo sustituiría solo si demuestra ser más rápido y igual de sound.
- **Submódulo TRL:** Search Verification (§4.4.1).
- **Coste:** df-PN ≤20 000 nodos, TT ≤16 384 entradas ≈1 MB, cancelable; PNS clásico ≈2 MB solo
  laboratorio; SAT/SMT offline, 100 MB+ y sin solver disponible.
- **Experimento:** los 100 puzzles de mate (60 mate en 1 + 40 mate en 2) y los 6 curados: demostrar
  o refutar; comparar `MateSolver` vs `df-PN` vs `PNS` en nodos, ms y memoria.
- **Métrica:** cobertura (demostrados/total), **soundness (0 falsos mates)**, mediana de ms, nodos,
  memoria pico de la TT.
- **Prioridad:** **P1** para df-PN (sube a **P0** si F1 demuestra que los fallos se concentran en
  mates); **P2** para SAT/SMT (solo laboratorio).

### D. Evolutionary Engine Optimization

- **Idea:** algoritmos evolutivos para parámetros de evaluación, extensiones, reducciones y orden.
- **Viable en este repo:** **solo offline**. Ya hay barrido de `SearchTuning`
  (`EngineTuningExperimentTest.kt:33-86`), `SelfEnrichment` y registro en `docs/engine-log.md`.
- **Mecanismo existente:** barrido manual de 5 configuraciones; no hay algoritmo evolutivo.
- **Submódulo TRL:** ninguno en runtime; ajusta umbrales/parámetros de la TRL y del motor en laboratorio.
- **Coste:** horas de CPU (4 núcleos, 7.5 GB); cero en APK; nunca en dispositivo por batería/térmica.
- **Experimento:** GA simple sobre 3–5 parámetros, población pequeña, fitness = solveRate − λ·nodos;
  entrenamiento 70 % y validación 30 % del corpus + match de 30 partidas contra Stockfish limitado.
- **Métrica:** held-out `solveRate`, Elo con IC, nodos.
- **Prioridad:** **P1** offline; **P2** como producto.

### E. Cross-Engine Intelligence

- **Idea:** usar MDV y Rusha para detectar desacuerdos, encontrar errores de evaluación y repartir
  presupuesto.
- **Viable en este repo:** **sí**, la infraestructura está hecha (`HybridEngineCoordinator`,
  `EvaluationNormalizer`, `CandidateMerger`, `TacticalArbiter`, `SearchBudgetManager`).
- **Mecanismo existente:** fusión de candidatas, WDL logístico, árbitro de mate en 1, presupuesto 60/40.
- **Defecto que lo limita:** Rusha no aporta score (`HybridEngineCoordinator.kt:86`) y su WDL neutro
  0.5 puede ganar a una línea MDV negativa (`HybridEngine.kt:75-80`); la extensión por brecha WDL es
  inalcanzable (`HybridEngineCoordinator.kt:158-165`).
- **Submódulo TRL:** Confidence + el propio coordinador (desacuerdo = señal).
- **Coste:** bajo; ambos motores ya corren en paralelo en dos hilos.
- **Experimento:** exponer en el banco (sin cambiar producción) la evaluación estática de Rusha sobre
  su jugada elegida y sobre las alternativas raíz; medir desacuerdo MDV-Rusha contra la verdad
  profunda. Brazos C/D.
- **Métrica:** tasa de blunders catastróficos evitados, `solveRate`, latencia, cuántas veces el
  desacuerdo señala un error real (precisión).
- **Prioridad:** **P0** (arreglar HYB-01/HYB-02 es más valioso que añadir capas).

---

## 8. MDV Engine Cross-Domain Research

Marco propuesto por el usuario: cinco áreas externas aplicadas al motor. La columna "Modo" aplica
el principio clave: **no todas las ideas deben entrar en el árbol de búsqueda**. Online = camino
caliente determinista, acotado y sin asignaciones; Offline = laboratorio, nunca empaquetado.

### 8.1 Filosofía de ciberseguridad aplicada: reglas primero, solvers después

La mayoría de la detección real no usa solvers pesados: usa **reglas simples y estadística básica**.
Los solvers (SAT/SMT/df-PN) se reservan para cuando hace falta una **prueba exacta** (¿hay mate
forzado? ¿es legal esta transposición?). La TRL adopta el mismo orden: reglas baratas en el camino
caliente; prueba formal solo bajo demanda y con presupuesto.

| Técnica ligera | Dónde vive | ¿Release-safe? | Coste real | Qué reemplaza / qué aporta |
|---|---|---|---|---|
| **Invariant monitoring** durante la búsqueda (rey nunca en jaque tras jugada legal; material consistente con capturas) | Test y `src/debug`; opcionalmente coordinador a nivel raíz | **Debug-only** por nodo; a nivel raíz, release-safe | Por nodo: 5–15 % (estimado); muestreado cada 1024 nodos: <1 %; raíz: despreciable | Sustituye gran parte de lo que un SAT demostraría sobre corrección de reglas; detecta bugs del JAR sin fuente |
| **Canary testing**: set fijo de posiciones trampa como regresión | `app/src/test` (JUnit/CI) | **Test-only** (nunca en APK) | 20–50 posiciones × 100 ms = 2–5 s en CI | Reemplaza pruebas manuales dispersas; congela mates, ahogado, al paso con clavada, promoción, zugzwang, repetición |
| **Z-score / ventana deslizante** sobre la evaluación | Online en Tactical Instability (coordinador/UI) | **Release-safe** | O(1) por iteración; pocos dobles; <1 µs | Sustituye a la entropía de Shannon online (necesita muchas muestras); se adapta a la varianza con 3–8 profundidades |
| **Checksums / hashing** (Zobrist o EPD canónico) | TT propia de la TRL (online); instrumentación por nodo solo en debug | **Release-safe** en la TT de la TRL; debug-only si se instrumenta MDV | 8 bytes/entrada + FEN completa solo al colisionar; despreciable | Detecta transposiciones corruptas y repeticiones con evaluación inconsistente; **no existe Zobrist en el motor** (la TT usa FEN hashCode, §3.5) |
| **Circuit breaker**: si un motor tarda o diverge demasiado, corta y usa el otro | Coordinador híbrido | **Release-safe** | Contadores + deadline; despreciable | Sustituye la espera ciega del deadline y buena parte de la detección pesada: si MDV diverge, decide Rusha o la última línea |

Política de compilación: `app/src/test` nunca entra en el APK; `app/src/debug` solo en el APK debug
(existe el source set, `app/src/debug`, con precedente documentado en `docs/agent-lessons.md:115-119`);
`app/src/main` es release-safe y debe pasar el presupuesto de §5. Nada de instrumentación por nodo en
release. En JVM, `assert` está desactivado por defecto: los invariantes de test se escriben con
`check`/JUnit, no con `assert`.

### 8.2 Cinco áreas de investigación cruzada

| Área | Ideas | Capacidad concreta | Qué se puede probar en esta máquina | Coste | Éxito medible | Modo |
|---|---|---|---|---|---|---|
| **Ciberseguridad** | Fuzzing, análisis diferencial, detección de anomalías | Fiabilidad y detección de errores del motor | Fuzz de `MdvSearch`/`BotEngine` con posiciones legales aleatorias (ya hay 2000 tableros en `PositionEditorTest`); diferencial MDV vs Rusha vs referencia profunda; auditoría de inestabilidad | Horas de CPU; 0 en APK | 0 crashes y 0 invariantes rotas en N=10 000 posiciones (PV legal, score acotado, mate coherente, termina); precisión del detector ≥ umbral | Online el detector acotado; fuzz y diferencial offline |
| **Verificación formal** | CEGAR, SAT, SMT, PNS/df-PN | Demostraciones y análisis táctico | df-PN en JVM sobre puzzles de mate; CEGAR = refinar con la PV de refutación (es el bucle de §4.4); SAT/SMT solo si se instala un solver externo | df-PN ≤1 MB online; PNS clásico ≈2 MB solo laboratorio; SAT 100 MB+ offline | df-PN demuestra los 100 puzzles de mate con 0 falsos mates y mediana < 50 ms; SAT/SMT solo comparativa documentada | df-PN online acotado; PNS/SAT/SMT offline |
| **Teoría de la información** | Entropía, información mutua, z-score | Detectar incertidumbre | Online: z-score/ventana deslizante sobre los scores por profundidad (más robusto con pocas muestras que la entropía). Offline: entropía de la distribución WDL de MultiPV e información mutua entre rasgos de inestabilidad y etiquetas de error | Insignificante online; minutos offline | MI > 0 con intervalo de confianza; el z-score mejora la precisión del disparo de verificación sin gastar >10 % más tiempo | z-score online; entropía/MI offline para calibrar |
| **Optimización** | Algoritmos evolutivos, scheduling | Distribuir recursos | GA de parámetros (línea D) y scheduler de presupuesto entre MDV/Rusha/TRL (línea A) | Horas de CPU offline; scheduler con contadores online | Held-out +≥3 posiciones o +30 Elo; scheduler con menos nodos para igual solveRate | Tuning offline; scheduler online |
| **IA** | Aprendizaje por refuerzo, aprendizaje local | Evaluación y adaptación | RL solo como prototipo offline en JVM (sin infra de entrenamiento en el repo); aprendizaje local ya existe: `HardPositionCorpus`, `SelfEnrichment`, `CatPatternAdapter` | Alto offline; 0 en APK | Una política aprendida que bata al scheduler greedy en held-out ≥5 % a igual presupuesto, o descartar | RL offline; adaptación local acotada |

**Regla de admisión online (propuesta):** un mecanismo solo entra en el APK si (1) es determinista,
(2) tiene tope de nodos/tiempo declarado, (3) se cancela, (4) no asigna en bucles calientes más allá
de listas acotadas, (5) no añade dependencias y (6) pasa el banco A/B/C/D. Todo lo demás se queda en
`app/src/test/` o fuera del repo.

---

## 9. Programa de investigación

### 9.1 Orden recomendado

1. **Medir primero (F0):** corpus, verdad de referencia y baseline A/B/C/D. Sin esto no hay veredicto.
2. **Señal barata (F1):** Instability + Confidence sobre datos que el motor ya emite (línea B).
3. **Arreglar el híbrido (F2a):** HYB-01/HYB-02 con verificación de mate en 1/2 y circuit breaker (líneas C y E).
4. **Demostrar mates (F2b):** df-PN acotado vs `MateSolver` y PNS clásico.
5. **Amenazas (F3):** Threat Analysis solo si F2 no explica los fallos.
6. **Asignación adaptativa (F4):** con la señal ya validada, repartir presupuesto (línea A).
7. **Aprender offline (F5):** evolución, entropía/información mutua, calibración (líneas D y áreas de información/optimización).
8. **Investigar (F6):** SAT/SMT, RL. Sin solver ni infra, quedan como documento.

### 9.2 Qué es un plan de una noche

- Arnés de banco sobre los 140 puzzles + 17 curados, con verdad profunda.
- Canarios mínimos en test (mate en 1/2, ahogado, al paso con clavada, promoción, repetición) e
  invariantes de rey/material en el arnés.
- Baselines A/B/C (MDV, Rusha, híbrido WDL) a 400/800 ms y d5; C vs D si F1 está listo.
- TRL v0: Tactical Instability (envolviendo `SearchAuditSession`) + Confidence con reglas deterministas.
- Tabla de resultados y decisión conservar/descartar.
- Nada de código de producción: todo en tests/experimentos, sin commit del plan.

Entregable medible: un informe con `solveRate`, `blunderRate`, nodos y p95 por brazo, y una recomendación binaria por mecanismo.

### 9.3 Qué es un plan de meses

- df-PN sound con TT de prueba acotada, umbrales de prueba/refutación y distancia de mate,
  integrado como verificación opcional.
- Threat Analysis completo (clavadas, ataques dobles, SEE propio acotado) y su calibración.
- Scheduler adaptativo con presupuesto por candidata y por motor.
- Confianza calibrada con información mutua y validación en dispositivo real de 4 GB.
- Tuning evolutivo con matches de fuerza y validación cruzada.
- Solo después: SAT/SMT offline y prototipo de RL.

### 9.4 Puertas de decisión

- **Gate 1 (tras F0):** ¿el corpus separa brazos? Si no, ampliar corpus.
- **Gate 2 (tras F1):** ¿la señal de inestabilidad predice errores con precisión suficiente? Si no, F2.
- **Gate 3 (tras F2a y F2b):** ¿la verificación elimina blunders sin pasar el presupuesto? Si no, descartar.
- **Gate 4 (tras F4):** ¿adaptativo gana a igual tiempo? Si no, revertir.

---

## 10. Riesgos y mitigaciones

| Riesgo | Prob. | Impacto | Mitigación |
|---|---|---|---|
| Sobreajuste a 140 puzzles | Alta | Alto | Validación cruzada; held-out; matches de Elo; no adoptar por una corrida |
| Ruido de etiquetas (la solución del puzzle asume defensa óptima) | Media | Medio | Verdad profunda como segunda etiqueta; descartar puzzles ambiguos |
| Latencia añadida en móvil | Alta | Alto | Presupuesto duro ≤15 %; una sola búsqueda extra; p95 medido en dispositivo |
| OOM por TT + TRL en 4 GB | Media | Alto | Tope de TT (requiere tocar motor), df-PN ≤1 MB, no guardar árboles |
| Duplicar `SearchAudit`/`TacticalArbiter`/`MateSolver` | Alta | Medio | Regla de reutilización; revisión de solapamiento por fase |
| Tests dependientes del tiempo (ya pasó, `docs/agent-lessons.md:66-70`) | Alta | Medio | Límites generosos; medir nodos además de ms; repetir 3 veces |
| Stockfish no disponible en otra máquina | Media | Medio | Los experimentos deben poder saltarse (`Assume`), como ya hacen |
| TRL se convierte en un segundo motor sin medirse | Media | Alto | Invariante "advisory": nunca cambia score; revisión de contrato |
| Rusha no cancelable contamina el presupuesto | Alta | Medio | Presupuesto propio y descarte; documentado (HYB/RUSHA-05) |
| JAR del núcleo sin fuente | Alta | Bajo | Construir solo sobre la API pública; no parchear el JAR |

---

## 11. Qué NO se puede medir sin dispositivo

- Latencia real p50/p95, jank de UI y comportamiento térmico/batería.
- Memoria real del heap, riesgo de OOM y presión de GC con la TT actual.
- Elo percibido por el jugador y calidad de la elección del gato en partida.
- Comportamiento del build release con R8 (solo hay smoke test, `docs/STATUS.md:28`).
- Flujos táctiles, promoción en UI y sensación de las animaciones.
- Consumo de la TRL mientras la app está en primer plano con Compose.

Lo que sí se puede medir aquí: corrección (tests JVM), nodos/tiempo en JVM, calidad táctica contra referencia profunda, memoria JVM estimada y todas las invariantes de contrato. Cualquier afirmación de "verificado en dispositivo" queda prohibida en este plan.

---

## 12. Preguntas abiertas

1. ¿La TRL vive en `engine/` (capa de motores) o en `ui/` como política del gato? La propuesta es `engine/trl/` para que la UI no dependa de ella.
2. ¿Confiar en el score de Rusha si se expone `BotEngine.evaluate` sobre la jugada elegida, o mantenerlo neutral y no compararlo?
3. ¿Cuál es la verdad de referencia aceptada para "error táctico": solución del puzzle, búsqueda profunda de MDV o Stockfish local? Cada una etiqueta distinto.
4. ¿La TRL puede vetar la elección "con riesgo de error" del gato, o solo avisar? El usuario debe decidir el producto.
5. ¿Se acepta tocar `MdvSearch` para exponer TT/estadísticas en una fase posterior, o la TRL queda estrictamente externa?
6. ¿Cuánto presupuesto total puede consumir la TRL sin degradar la sensación de juego (¿150 ms? ¿250 ms?).
7. ¿df-PN debe ser sound a todo coste (si no demuestra, `UNKNOWN`) o se acepta "probable" con etiqueta distinta? ¿La TT de prueba se comparte entre candidatas de la misma jugada o se limpia por candidata?
8. ¿El corpus de 140 puzzles es suficiente para detectar diferencias de 3 posiciones, o hay que generar uno propio con semilla fija?
9. ¿Se adopta el marco cross-domain como hoja de ruta documental o solo como inspiración? No todas sus áreas tienen sitio en un motor JVM de móvil.

---

## 13. Recomendación final

Empezar por **F0 + F1** (líneas B y E, prioridad P0): son baratas, no tocan los motores y producen evidencia sobre la hipótesis central. La filosofía es la de ciberseguridad real: reglas y estadística primero (invariantes en debug, canarios en test, z-score y circuit breaker en release), y prueba exacta solo cuando haga falta. Solo si la señal de inestabilidad/desacuerdo predice errores reales tiene sentido invertir en **df-PN** (P1; P0 si los fallos se concentran en mates), después en Threat Analysis (P1) y en la asignación adaptativa (A, P0 conceptual pero dependiente de F1). El tuning evolutivo (D), SAT/SMT y RL son laboratorio, nunca APK. La TRL debe quedarse en **advisory**: si en algún momento necesita cambiar la evaluación del motor para funcionar, es otra cosa y requiere otro plan.

---

## Cambios tras QA

QA independiente: **APROBAR CON CAMBIOS**. Aplicadas las 6 correcciones; no se tocó código y el plan
no se commitea.

1. **Alta · §6.1:** el corpus Lichess se normaliza aplicando el `setup` del rival (validando
   legalidad), la verdad es `line.first()` sobre la posición resultante y hay canario de turno
   inicial; `PuzzleLibrary` tiene 16 curadas (el 17 de `STATUS.md` cuenta también la declaración de
   la clase).
2. **Media · §6.2/§6.4:** diseño factorial explícito A = MDV, B = Rusha, C = híbrido WDL sin TRL,
   D = C + TRL; F0 corre A/B/C y el efecto TRL se mide C vs D en F1.
3. **Media · §4.4:** re-búsqueda desde la posición tras la candidata, `verifiedCp = -score` en
   perspectiva original, criterios CONFIRMED/REFUTED/UNKNOWN; `maxNodes` solo en bucles propios
   porque `MdvSearch` ignora `SearchLimits.nodes` (implementarlo sería cambio de motor).
4. **Media · F2:** separado en F2a (árbitro de mate en 1/2, sin df-PN) y F2b (df-PN vs `MateSolver`),
   cada uno con su criterio conservar/descartar.
5. **Media · F5/§6.3:** Elo deja de ser puerta de F5; ±30 Elo exige ≈500 partidas (±681/√n) y el
   cálculo de potencia se declara antes de usarlo.
6. **Baja · §4.4.1/§5:** layout de TT de prueba de 32 B/entrada (clave `long` + checksum, pn/dn
   saturados, jugada, distancia, generación), 512 KB; sin campo de turno (ya está en el EPD); FEN
   completa solo en tabla de debug aparte.

Nota adicional surgida al aplicar lo anterior: `MateSolver` vive en `ui/chess/`, así que si la TRL
se ubica en `engine/` habrá que moverlo o envolverlo (decisión pendiente, §12).
