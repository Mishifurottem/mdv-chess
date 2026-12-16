# Changelog

Todos los cambios notables de MDV Chess. Formato basado en
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [0.3.0-alpha] - 2026-12-15

Primera versión pública (pre-release).

### Added

- Interfaz con cinco secciones: Inicio, Jugar, Analizar, Entrenar y Biblioteca, más Ajustes.
- Juego local contra el motor o entre dos jugadores, con reloj opcional.
- Análisis de posiciones con importación PGN/FEN, navegación y evaluación del motor.
- Entrenamiento con puzzles offline y validación de mate forzado.
- Biblioteca local de partidas (PGN) y posiciones (FEN).
- Motores **MDV Engine** (propio) y **Rusha** (ligero).
- Reloj personalizado (minutos e incremento) y dificultad del bot en 13 niveles.
- Puzzles recomendados según las partidas contra el bot y la precisión por categoría.
- 14 paletas de tablero (combinaciones HEX sin derechos) y 140 puzzles CC0 de Lichess.
- Textos de licencias dentro del APK (`assets/legal/`).
- Firma de release y verificación SHA-256 publicada.

### Changed

- Identidad del desarrollador documentada: MDV Software / Mishifu, desarrollador independiente.
- Repositorio reorganizado con descripción, topics y documentación pública.

### Fixed

- Apartado de puzzles: selección de casillas vacías, movimientos de promoción, estado
  pegado entre puzzles con el mismo FEN y bloqueo del tablero si el validador de mate
  se cancelaba.
- Motor Calvin: el dex escribible hacía que ART abortara el proceso.

### Removed

- Stockfish y el motor Calvin, junto con sus recursos, para reducir dependencias y avisos.

### Security

- Keystore de release y contraseñas fuera del repositorio.
- Sin permiso de Internet (solo `VIBRATE`).
- Revisión de datos sensibles: sin claves, rutas personales ni secretos en el historial.
