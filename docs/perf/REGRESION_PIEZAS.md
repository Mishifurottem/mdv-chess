# Regresión: pieza que desaparece tras moverse

**Estado:** corregida en código y probada en JVM · **verificación en dispositivo pendiente**
(no había teléfono conectado al cerrar).
**Origen:** regresión de U4 (`8c43f42`, separación del tablero en capa estática y animada).

## Síntoma

Tras mover una pieza (propia o del bot), la pieza desaparece del tablero aunque la
jugada figura en la lista y la partida sigue. Casos vistos:

- Jugar, dos jugadores: `1. e4` → el peón de e4 no se dibuja.
- Entrenar, puzzle "Técnica de dama I" (`PuzzleLibrary.kt:47`,
  FEN `k7/8/8/1Q6/3K4/8/8/8 w`): tras `a8a7`, el rey negro de a7 no se dibuja.
- En los sets con PNG, `bk.png` existe y es arte negro con detalles blancos.

## Causa

En `ChessBoard` la capa estática oculta el destino del último movimiento
(`hiddenDuringMove`) para que lo dibuje la capa animada. La capa animada solo
pintaba la pieza mientras `progress < 1`; al asentarse dejaba de hacerlo, pero la
estática seguía ocultándola. La pieza **sí está en la posición**: se perdía solo
en el dibujo.

Prueba de que no es el núcleo: `ChessBoardLayersTest` aplica `d4d5 a8a7` y
comprueba que la posición resultante tiene `'k'` en a7 y `'.'` en a8.

## Corrección

- El contrato entre capas vive en `ChessBoardLayers.kt`:
  - `hiddenSquares(lastMove, position)`: casillas que oculta la capa estática
    (destino de la pieza y, en enroque, torre).
  - `movingPieces(lastMove, position)`: piezas que pinta la capa animada.
  - `overlayPieces(moving, animationDone)`: la animación no suelta la propiedad
    de la casilla; al terminar se sigue dibujando.
- `ChessBoard` usa esas funciones en ambas capas.

## Evidencia

- `ChessBoardLayersTest` (nuevo): con la regresión, fallan los dos tests del
  contrato ("al terminar la animación"); corregido, pasan.
- Suite completa JVM en verde y `:app:assembleDebug` en verde.
- Captura "antes" (2 jugadores, tras e4, peón ausente): `16-ANTES-tras-mover.png`
  en /tmp/opencode/repro (fuera del repo).
- Captura "después": pendiente de dispositivo.

## Verificación en dispositivo (cuando vuelva)

Requisitos: APK release con la corrección, firmado con clave debug e instalado
con `install -r` para conservar datos; pantalla despierta
(`adb shell svc power stayon true`).

```sh
# 1) Jugar en dos jugadores
#    Jugar → Dos jugadores → Empezar partida → mover e2-e4
adb exec-out screencap -p > jugar-e4.png

# 2) Puzzle (si sale "Técnica de dama I")
#    Entrenar → jugar hasta la jugada 2/3 tras a8a7
adb exec-out screencap -p > puzzle-a7.png
```

Criterio:

- En `jugar-e4.png` el peón se ve en e4 (y "1. e4" en la lista).
- En `puzzle-a7.png` el rey negro se ve en a7.
- Opcional, por píxeles: recortar la casilla de destino y comprobar que hay
  píxeles casi negros (con las piezas blancas del puzzle ya se ve a simple
  vista).
- Repetir con el bot: mover una pieza propia, esperar su respuesta y comprobar
  que la pieza del bot tampoco desaparece.
