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
| 1 / 2 | `HybridEngineCoordinator` + árbitro WDL + cancelación | PARTIAL | Implementado en `engine/hybrid/`; falta extensión táctica acotada y stress real |
| 1 / 3 | Benchmarks y tests de motor | PARTIAL | 13 tests JVM (normalización, mezcla, presupuesto, árbitro, paralelo, fallback, cancelación, integración real); faltan benchmarks de fuerza/tiempo |
| 2 | Room, `CoreReadOnlyPort`, `PatternAnalyzer`, sondas | PLANNED | Pendiente |
| 3 | Personalidades, emociones, eventos, jefe secreto | PLANNED | Pendiente |
| 4 | Multimedia, SAF, privacidad, cierre CI | PLANNED | Pendiente |

**Gate Sprint 1:** NO cumplido del todo. Hay build verde y pruebas de HYB-01..03, pero faltan: extensión táctica acotada conectada, stress de cancelación con motores reales y benchmarks reproducibles.

## Requisitos críticos

| ID | Requisito | Estado | Nota |
|---|---|---|---|
| HYB-01 | Presupuesto global compartido | PARTIAL | `SearchBudgetManager` reparte 60/40; probado en JVM |
| HYB-02 | Cancelación real Kotlin/nativa | PARTIAL | Token + generación + deadline + 2 hilos dedicados y degradación probada; Rusha no es interrumpible dentro de su búsqueda |
| HYB-03 | Árbitro táctico no circular | PARTIAL | Prioridad lexicográfica + WDL + validación de mate en 1; WDL sin calibrar (`DEFAULT_TUNABLE`) |
| PRIV-01 | Permisos/backup/16 KB sobre binario final | PARTIAL | APK actual sin `INTERNET` y `allowBackup=false`; 16 KB verificado en `.so` de AndroidX; AAB no existe |
| PRIV-02 | Licencia verificable por recurso | PARTIAL | 7 gatos CC0/PDM registrados; WhatsApp y WAV `BLOCKED` |
| DB-01 | Aislamiento CORE/CHARACTERS | PLANNED | No hay Room todavía |
| DB-02 | Exclusión de sondas | PLANNED | No existe `is_probe` |
| DB-03 | Importación SAF transaccional | PLANNED | |

## Límites conocidos

- Núcleo de reglas en JAR sin fuente.
- Sin assets de gatos empaquetables (solo staging CC0).
- Sin Room ni personajes: Sprint 2 parte de cero.
- Validación runtime de R8 solo con smoke test.
