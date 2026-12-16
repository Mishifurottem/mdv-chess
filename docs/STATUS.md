# Estado del proyecto

Estado técnico real de MDV Chess `0.3.0-alpha` (a fecha 2026-12-15).

Estados: **VERIFIED** · **IMPLEMENTED** · **PARTIAL** · **KNOWN ISSUE** · **BLOCKED**.

## Funcionalidades verificadas

| Área | Estado | Evidencia |
|---|---|---|
| Compilación debug y release | VERIFIED | `./gradlew :app:assembleDebug assembleRelease` |
| Reglas y núcleo (perft, FEN, PGN, mate) | VERIFIED | `tools/core-check.sh` + `app/libs/mdv-chess-core.jar` |
| Motor MDV Engine | VERIFIED | `MdvSearchTest` (6 pruebas) |
| Motor Rusha | VERIFIED | `RushaEngineTest` (4 pruebas) |
| Protocolo y cliente UCI | VERIFIED | `UciProtocolTest`, `UciEngineClientTest` |
| Biblioteca de puzzles curada | VERIFIED | `PuzzleLibraryTest` (FEN, solución y mate forzado) |
| Puzzles CC0 de Lichess (140) | VERIFIED | `LichessPuzzlesTest` (setup, solución y mate forzado) |
| Recomendación de puzzles | VERIFIED | `TrainingTest` (7 pruebas) |
| Escala de 13 niveles | VERIFIED | `BotLevelsTest` (3 pruebas) |
| Sin permiso de Internet | VERIFIED | `aapt2 dump permissions` del APK: solo VIBRATE |
| Instalación en dispositivo | VERIFIED | Z2464N (Android 15) por ADB |
| Puzzle resuelto por toques | VERIFIED | Mate en 1 resuelto y detectado en el dispositivo |
| Jugada incorrecta | VERIFIED | Se revierte y muestra aviso en el dispositivo |

Total de pruebas unitarias: **41** (todas en verde).

## Implementado sin verificación completa en dispositivo

| Área | Estado | Nota |
|---|---|---|
| Reloj personalizado (minutos + incremento) | IMPLEMENTED | Compila; pendiente de probar en el teléfono |
| Selector de dificultad 1–13 | IMPLEMENTED | Compila; pendiente de probar en el teléfono |
| Flujo de puzzles recomendados | IMPLEMENTED | Lógica probada; pendiente de revisar en el teléfono |
| 8 paletas de tablero CC0 | IMPLEMENTED | Valores HEX; pendiente de revisión visual |
| Build v9 | IMPLEMENTED | Subida al release; no instalada en el dispositivo |

## Parcial

| Área | Estado | Limitación |
|---|---|---|
| Promoción (UI) | PARTIAL | Probada en tests; falta ejercitarla en el dispositivo |
| Revisión visual de la interfaz | PARTIAL | No se ha revisado píxel a píxel |
| Fuerza del bot | PARTIAL | El Elo no está calibrado; los niveles solo limitan profundidad y tiempo |
| Análisis MultiPV | PARTIAL | Funciona con el motor MDV; sin verificación exhaustiva |

## Problemas conocidos

- El solver de mate en 3 puede tardar unos segundos en dispositivos lentos.
- Hay FEN repetidos entre categorías curadas (p. ej. finales y mate en 2).
- El texto del diálogo de créditos usa el idioma del sistema.

## Bloqueos

Ninguno.

## Pendiente

- Instalar y revisar la build v9 en dispositivo.
- Calibrar la fuerza del bot por niveles.
- Ampliar la colección de puzzles si se desea.
