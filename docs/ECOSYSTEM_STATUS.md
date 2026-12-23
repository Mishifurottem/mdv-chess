# Estado del ecosistema

Leyenda: `PLANNED` · `IMPLEMENTED` · `VERIFIED` · `PARTIAL` · `BLOCKED` · `DEPRECATED`.

**Última actualización:** 2026-12-20 · rama `feat/ecosystem-v4`
**Versión de producto en preparación:** `mdv_chess_v16 gamma` (`versionCode 16`), sustituye a `v12-beta`.

## Sprints

| Sprint / fase | Entregable | Estado | Evidencia |
|---|---|---|---|
| 1 / 0 | `docs/REPO_AUDIT.md` | VERIFIED | Auditoría del repo real (motores, datos, assets, toolchain) |
| 1 / 0 | `docs/ARCHITECTURE.md` | VERIFIED | Diseño de 3 subsistemas y reglas de dependencia |
| 1 / 0 | `docs/DECISIONS.md` | VERIFIED | Mapeos, `DEFAULT_TUNABLE` y decisiones |
| 1 / 0 | `docs/ECOSYSTEM_STATUS.md` | VERIFIED | Este documento |
| 1 / 1 | Estabilización de motores | PARTIAL | Sin cambios destructivos; motores reales caracterizados en REPO_AUDIT |
| 1 / 2 | `HybridEngineCoordinator` + árbitro WDL + cancelación | VERIFIED | `engine/hybrid/`: 2 hilos dedicados, presupuesto 60/40, extensión única (+35 %) probada, degradación limpia |
| 1 / 3 | Benchmarks y tests de motor | VERIFIED | 17 tests de motor (4 clases), integración real y benchmark por presupuesto (200/800 ms) con salida en el informe de tests |
| 2 | Room, `CoreReadOnlyPort`, `PatternAnalyzer`, sondas y respaldo SAF | PARTIAL | Room 2.7.1 + KSP2: 10 entidades CORE/CHARACTERS, esquema v2 con migración 1→2, puerto de solo lectura, importación heredada no destructiva, respaldo/restauración SAF transaccional (ZIP+JSON, checksums, límites anti zip-bomb/zip-slip, modos completo/selectivo, versión de esquema). 164 tests en verde (Robolectric con SQLite real). Personajes solo esquema: falta su lógica (Sprint 3) |
| 3 | Personalidades, emociones, eventos, jefe secreto | PARTIAL | Núcleo felino puro y persistencia en CHARACTERS: 11 gatos, 5 perillas, suelo táctico, 6 emociones, Cat Event Director (3 compuertas) y jefe secreto. Sin cambios de UI; falta la integración con la partida/pantallas |
| 4 | Multimedia, SAF, privacidad, cierre CI | PARTIAL | Respaldo SAF adelantado al Sprint 2. Multimedia de gatos: `cats_manifest.json` validado + caché LRU perezosa, degradando a marcador si falta el recurso. Privacidad centralizada (`PrivacyController`, dispatcher silencioso) y respaldo del sistema anulado también con `fullBackupContent`/`dataExtractionRules`. Auditoría offline y de manifiesto automatizada y alineación 16 KB verificada en el APK. Suite instrumentada en Z2464N (Android 15): 7 tests de BD y respaldo reales en verde. Pendiente: integrar multimedia/UI, notificaciones del sistema (opcionales) y validación visual en dispositivo |

**Gate Sprint 1:** CUMPLIDO con salvedades (2026-12-20): build verde, extensión táctica conectada, stress real y benchmark reproducible; las suites de motor (`HybridEngineTest`, `HybridEngineIntegrationTest`, `MdvSearchTest`, `UciProtocolTest`, `UciEngineClientTest`) siguen en verde en la ejecución actual. Las suites con nombres del plan (`ParallelSearchTest`, `EngineConcurrencyTest`, …) no existen como clases separadas: sus casos están cubiertos dentro de las clases reales (paralelismo, cancelación, fallback, presupuesto, normalización WDL, fusión de candidatos). Salvedad: Rusha no es interrumpible dentro de su búsqueda (se degrada y se descarta su resultado); WDL sin calibrar (`DEFAULT_TUNABLE`).

**Nota de capturas:** las imágenes de `capturas/` son de `0.3.0-alpha`; falta regenerarlas con `v12-beta` (pendiente de cierre).

## Requisitos críticos

| ID | Requisito | Estado | Nota |
|---|---|---|---|
| HYB-01 | Presupuesto global compartido | VERIFIED | `SearchBudgetManager` reparte 60/40; probado en JVM e integración |
| HYB-02 | Cancelación real Kotlin/nativa | PARTIAL | Token + generación + deadline + 2 hilos dedicados y degradación probada; Rusha no es interrumpible dentro de su búsqueda |
| HYB-03 | Árbitro táctico no circular | VERIFIED | Prioridad lexicográfica, WDL normalizado, mate dominante y evitación de mate en 1 probadas; calibración pendiente (`DEFAULT_TUNABLE`) |
| PRIV-01 | Permisos/backup/16 KB sobre binario final | PARTIAL | APK actual sin `INTERNET` y `allowBackup=false`; 16 KB verificado en `.so` de AndroidX; AAB no existe |
| PRIV-02 | Licencia verificable por recurso | PARTIAL | 7 gatos CC0/PDM registrados; WhatsApp `BLOCKED`; WAV propios verificados; MP4 de arranque pendiente de reemplazo |
| DB-01 | Aislamiento CORE/CHARACTERS | PARTIAL | Una BD Room con separación lógica; CORE solo se lee por `CoreReadOnlyPort` (lista blanca verificada en `DatabaseIsolationTest`) y la escritura vive en `CoreImportDao`/`BackupRestoreDao` (sin update/delete fuera de la restauración). Falta conectar la UI |
| DB-02 | Exclusión de sondas | VERIFIED | Esquema con `is_probe`, `has_probe` y `probe_triggered_at_ply`; las consultas base excluyen `is_probe = 1` y las de sonda son explícitas; reglas `ProbePolicy` y exclusión en BD real probadas |
| DB-03 | Importación SAF transaccional | VERIFIED | ZIP+JSON con checksums; límites anti zip-bomb/zip-slip; versión de esquema (igual/menor/mayor); restauración en una transacción con rollback; modos completo/selectivo; `SafBackupServiceTest`, `BackupArchiveTest`, `BackupCodecTest` |

**Gate Sprint 2:** CUMPLIDO (2026-12-20). Equivalencia de nombres del plan con las suites reales:

| Nombre del plan | Prueba real |
|---|---|
| `LearningIsolationTest`, `CatMemoryIsolationTest`, `CatResetIsolationTest` | `DatabaseIsolationTest` (puerto sin escrituras; `SET NULL` en CORE y `CASCADE` en satélites) |
| `PatternConfidenceTest` | `LearningCoreTest` (niveles UNKNOWN/PROVISIONAL/CONFIRMED) |
| `ProbeValidationTest` | `MdvDatabaseTest` (exclusión de sondas) + `LearningCoreTest` (`ProbePolicy`) |
| `LearningPersistenceTest` | `MdvDatabaseTest` + `LegacyMigrationTest` |
| `DatabaseMigrationTest` | caso v1→v2 dentro de `SafBackupServiceTest` (esquema antiguo desde `app/schemas/`, migrado en temporal) |
| `DatabaseIntegrityTest` | `BackupCodecTest` (FK, unicidad, conteos) + `MdvDatabaseTest` |
| `BackupRestoreTest` | `SafBackupServiceTest` (ida y vuelta, rollback, selectivo, versión futura, JSON corrupto) |

### Sprint 3 · núcleo felino (sin cambios de UI)

| Pieza | Estado | Evidencia |
|---|---|---|
| 11 gatos base y 5 perillas | VERIFIED | `CatRosterTest`: ids/nombres únicos, perillas 0..100, estilo acotado |
| `tactical_floor` explícito | VERIFIED | `CatRosterTest`: la precisión efectiva nunca baja del suelo ni con perillas a 0 |
| 6 estados emocionales | VERIFIED | `EmotionEngineTest`: transiciones, rachas, decaimiento, determinismo |
| Cat Event Director (3 compuertas) | VERIFIED | `CatEventDirectorTest`: máx. 2/semana, máx. 2 en cola, progreso, variedad, sin campos de compra |
| Jefe secreto | VERIFIED | `SecretBossTest`: nunca en primera sesión, umbrales, ya derrotado, fuera del roster |
| Persistencia CHARACTERS | VERIFIED | `CatStateRepositoryTest`: siembra idempotente, perillas, ánimo, memoria y CORE intacto |
| Auto-auditoría del motor | VERIFIED | `SearchAuditTest`: saltos anómalos entre profundidades y cambio de mate a partir de las iteraciones reales que ya emite `MdvSearch` |
| Agrupación de puntos ciegos | VERIFIED | `BlindSpotClustererTest`: similitud Jaccard, umbral único, familias con id estable |
| Patrones del jugador | VERIFIED | `PlayerPatternsTest`: aperturas repetidas, motivos de error, respuesta a amenazas con `PatternAnalyzer` |
| Ajuste de gatos por patrones | VERIFIED | `CatPatternAdapterTest`: solo lectura, acotado y respetando el suelo táctico |
| Roster visual (rectángulos + humor) | IMPLEMENTED | `CatsSection`: 11 tarjetas con color por emoción y persistencia del ánimo; comprobado en Z2464N (Rulo pasó de Feliz a Emocionado al tocar) |
| Integración en partida | IMPLEMENTED | `PlaySection`: el gato rival rota por partidas, modula profundidad/tiempo (con MultiPV y riesgo de error), la auditoría corre en vivo y sus hallazgos se registran; el ánimo se actualiza al terminar. Comprobado en Z2464N: “Contra Rulo”, respuesta del bot (`1. e4 Nf6`) sin crashes. La pestaña Gatos muestra los puntos ciegos agrupados |

**Experimento local con Stockfish (no empaquetado):** `CatLearningExperimentTest` (se salta si no hay Stockfish). Con 24 partidas y apertura repetida: apertura CONFIRMED, 4 motivos de error CONFIRMED, respuesta a amenazas 22 % (340 muestras) y los 11 gatos con +1 de profundidad y peso táctico ≥ suelo+10. Stockfish es un oráculo de desarrollo: no entra al repo ni al APK.

## Límites conocidos

- Núcleo de reglas en JAR sin fuente.
- Sin assets de gatos empaquetables (solo staging CC0).
- Room ya tiene esquema e importación probada, pero todavía no está conectado al arranque ni a la UI; los personajes solo tienen esquema.
- **Laboratorio de posiciones oculto temporalmente** (`UiFeatures.LABORATORY_ENABLED = false`): se detectaron errores en masa y se cerró su pestaña hasta corregirlo. El editor y sus tests siguen en el repo; reactivarlo es cambiar el interruptor a `true`.
- Validación runtime de R8 solo con smoke test.
