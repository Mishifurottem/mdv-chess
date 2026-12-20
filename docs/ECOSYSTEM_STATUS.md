# Estado del ecosistema

Leyenda: `PLANNED` · `IMPLEMENTED` · `VERIFIED` · `PARTIAL` · `BLOCKED` · `DEPRECATED`.

**Última actualización:** 2026-12-20 · rama `feat/ecosystem-v4`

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
| 2 | Room, `CoreReadOnlyPort`, `PatternAnalyzer`, sondas | PARTIAL | Room 2.7.1 + KSP2 integrados: 10 entidades CORE/CHARACTERS con índices y FKs, esquema v1 exportado, puerto de solo lectura, importación no destructiva e idempotente desde `.mdvlib` y `SharedPreferences`; 132 tests en verde (4 de BD real bajo Robolectric) y Kover 20.08 % de líneas. Personajes solo esquema: falta su lógica |
| 3 | Personalidades, emociones, eventos, jefe secreto | PLANNED | Pendiente |
| 4 | Multimedia, SAF, privacidad, cierre CI | PLANNED | Pendiente |

**Gate Sprint 1:** CUMPLIDO con salvedades (2026-12-20): build verde, 105 tests, extensión táctica conectada, stress real y benchmark reproducible. Salvedad: Rusha no es interrumpible dentro de su búsqueda (se degrada y se descarta su resultado); WDL sin calibrar (`DEFAULT_TUNABLE`).

## Requisitos críticos

| ID | Requisito | Estado | Nota |
|---|---|---|---|
| HYB-01 | Presupuesto global compartido | VERIFIED | `SearchBudgetManager` reparte 60/40; probado en JVM e integración |
| HYB-02 | Cancelación real Kotlin/nativa | PARTIAL | Token + generación + deadline + 2 hilos dedicados y degradación probada; Rusha no es interrumpible dentro de su búsqueda |
| HYB-03 | Árbitro táctico no circular | VERIFIED | Prioridad lexicográfica, WDL normalizado, mate dominante y evitación de mate en 1 probadas; calibración pendiente (`DEFAULT_TUNABLE`) |
| PRIV-01 | Permisos/backup/16 KB sobre binario final | PARTIAL | APK actual sin `INTERNET` y `allowBackup=false`; 16 KB verificado en `.so` de AndroidX; AAB no existe |
| PRIV-02 | Licencia verificable por recurso | PARTIAL | 7 gatos CC0/PDM registrados; WhatsApp y WAV `BLOCKED` |
| DB-01 | Aislamiento CORE/CHARACTERS | PARTIAL | Una BD Room con separación lógica; CORE solo se lee por `CoreReadOnlyPort` y la escritura vive en `CoreImportDao` (INSERT IGNORE, sin update/delete). Falta conectar la UI |
| DB-02 | Exclusión de sondas | VERIFIED | Esquema con `is_probe`, `has_probe` y `probe_triggered_at_ply`; las consultas base excluyen `is_probe = 1` y las de sonda son explícitas; reglas `ProbePolicy` y exclusión en BD real probadas |
| DB-03 | Importación SAF transaccional | PLANNED | |

## Límites conocidos

- Núcleo de reglas en JAR sin fuente.
- Sin assets de gatos empaquetables (solo staging CC0).
- Room ya tiene esquema e importación probada, pero todavía no está conectado al arranque ni a la UI; los personajes solo tienen esquema.
- Validación runtime de R8 solo con smoke test.
