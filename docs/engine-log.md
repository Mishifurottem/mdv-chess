# Registro de experimentos del motor

Una fila por experimento, incluidos los negativos. Formato y método en
`.opencode/skills/engine-dev/SKILL.md`.

| Fecha | Cambio | Base | Resultado | Decisión |
|---|---|---|---|---|
| 2026-12-20 | Aprendizaje de gatos con Stockfish 19 local (`CatLearningExperimentTest`) | 24 partidas, apertura repetida, lado débil aleatorio, oráculo Stockfish depth 4 | Apertura CONFIRMED (24); 4 motivos de error CONFIRMED (182 errores); amenazas 22 % (340 muestras); 11 gatos con +1 profundidad y peso táctico ≥ suelo+10 | Se mantiene: experimento de desarrollo; Stockfish no entra al repo ni al APK |
| 2026-12-20 | Ventanas de aspiración (±50 cp) en la profundización iterativa (`MdvSearch`) | d5: inicio 25 973 · kiwipete 606 133 · medio 163 451 nodos | d5: inicio 22 645 (−13 %) · kiwipete 312 289 (−48 %) · medio 121 647 (−26 %); tácticas 42/45 igual; MDV vs Stockfish profundo 44/45 (antes 42/45); suite 257 tests verde | Adoptado |
| 2026-12-20 | Extensión de jaque (`ply < 32`) en `MdvSearch.negamax` | Zoo con Stockfish máx (Skill 20, 2 s): soluciones 72/75 · vs SF 70/75 (93 %) · zoo 26/31 (83 %) · fuera 44/44 · d5 kiwipete 312 289 nodos | Soluciones 73/75 · vs SF 72/75 (96 %) · zoo 33/36 (91 %) · fuera 39/39; reproducido 2 veces; d5 kiwipete 363 926 nodos (+16 %) | Adoptado |
| 2026-12-20 | Barrido de `SearchTuning` (aspiración 25/50/100, extensión on/off, tope 16) sobre 45 tácticas | d5 y 150 ms por configuración | d5: todas 43/45; nodos 1,17 M (sin extensión) a 1,74 M (asp 25). A 150 ms: asp 25 y 100 → 43/45; asp 50 y sin extensión → 42/45. Sin ganador reproducible | Se mantienen los valores adoptados; sin cambio |
| 2026-12-20 | Ordenar la jugada del root con la del TT de la iteración anterior | d5: 22 645 / 363 926 / 127 660 nodos | d5: 22 400 / 363 926 / 127 660 (−1 % / 0 % / 0 %) | Revertido (sin mejora reproducible) |
| 2026-12-20 | Reaprendizaje sobre corpus difícil (`SelfEnrichmentExperimentTest`) | 2 posiciones documentadas; configs por defecto / asp 25 / sin extensión, d5 | Corpus 2→2 (Stockfish no aportó nuevas en esta corrida); todas 1/2 (50 %), recomendación "sin extensión" por menos nodos (24 623) | Sin cambio: empate en aciertos, decide el coste |
| 2026-12-20 | Match MDV vs Stockfish limitado (`UCI_Elo` 1600, `AdaptiveEloExperimentTest`) | 30 partidas, 100 ms/jugada, aperturas aleatorias, colores alternos | 13W-2D-15L → 14/30 → **Elo de rendimiento 1577 ±124** | Línea base de fuerza registrada; sin cambio de código |
