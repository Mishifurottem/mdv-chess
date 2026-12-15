# MDV Chess · 0.3.0-alpha

Estación de ajedrez Android **100 % local**: juego, análisis, entrenamiento y biblioteca
sin cuentas, sin red y sin telemetría.

- **Paquete:** `mdv.chess.app`
- **Creadores:** Mishifu
- **Licencia:** Apache-2.0 (`LICENSE`)
- **Informe técnico:** [`INFORME_0.3.0.md`](INFORME_0.3.0.md)

## Secciones

| Sección | Contenido |
|---|---|
| **Inicio** | Accesos rápidos, continuar partida, estadísticas resumidas y estado del motor. |
| **Jugar** | Contra el bot o dos jugadores, color, dificultad, relojes con incremento, deshacer, rendirse, tablas y promoción. |
| **Analizar** | Importar PGN/FEN, navegar jugadas, analizar con el motor, evaluar la línea principal, gráfico de evaluación y clasificación de jugadas. |
| **Entrenar** | Puzzles offline (mate en 1/2/3, tácticas y finales) con validación de mate forzado, pista, racha y estadísticas. |
| **Biblioteca** | Partidas PGN y posiciones FEN persistentes, favoritos, importar/exportar/compartir y laboratorio de posiciones. |

Los **Ajustes** se abren con el engranaje de la cabecera: tema, conjunto de piezas,
tablero, coordenadas, flecha, vibración, motor, datos y créditos.

## Motor

- **MDV Engine** (propio, local): negamax alfa-beta con profundización iterativa,
  tabla de transposición, quiescencia, ordenamiento MVV-LVA/killers/historial y
  evaluación material + tablas de posición. La fuerza en Elo **no está calibrada**;
  los niveles solo limitan profundidad y tiempo.
- **Experimental**: bot básico conservado como alternativa ligera.
- **Calvin 6.1.1 (MIT)**: incluido. Corre en ART vía `app_process`; su NNUE fue adaptado
  a Android sin la Java Vector API (ver `third_party/calvin/MODIFICATIONS.md`).

## Interfaz

MDV Tactical Interface: fondo `#080D12`, superficies planas `#101820`/`#17232C`,
acento verde `#56F0A5` y cian `#45C8E8`, texto `#E6EDF3`. Tipografía **Inter** para
texto y **JetBrains Mono** para datos del motor, relojes y cifras (ambas SIL OFL).
Secciones deslizables con pager horizontal y pastillas de selección estilo WhatsApp.
Temas en Ajustes: Sistema, Claro, Oscuro y **Gótico mate** (negro mate, serif en títulos,
oro envejecido y oxblood).

## Estructura del proyecto

```
app/
  src/main/java/mdv/chess/
    app/
      engine/      ChessEngine, MdvSearch, UciProtocol, UciEngineClient,
                   UciChessEngine, CalvinEngine, EngineManager, LegacyBotEngine
      data/        AppPrefs, GameLibrary, StatsStore, PuzzleLibrary
      ui/
        chess/     modelos, estado de partida, SAN/PGN, mate solver, bot legado
        components/ tablero, panel táctico, pastillas, gráfico, comunes
        screens/   Inicio, Jugar, Analizar, Entrenar, Biblioteca, Ajustes
        theme/     colores, tipografía y tema Material 3
      MainActivity.kt
    libs/mdv-chess-core.jar   núcleo de ajedrez recuperado de la APK original
  src/test/                   18 pruebas JUnit
tools/
  core-check.sh               verificación del núcleo (perft, reglas, FEN/SAN)
  core-test/CoreTest.java
  run-phone.sh                compilar + instalar + abrir por ADB
```

El núcleo `mdv.chess.core` se recuperó de la APK original con jadx y se empaquetó como
JAR (Kotlin metadata neutralizada para convivir con la toolchain local). Se verificó con
perft exacto y comparación contra python-chess; ver el informe.

## Licencia

MDV Chess se distribuye bajo **Apache-2.0** (`LICENSE`). Calvin (MIT), Inter y
JetBrains Mono (OFL 1.1) y AndroidX/Kotlin (Apache-2.0) son compatibles y sus avisos
están en `THIRD_PARTY_NOTICES.md` (también dentro del APK en `assets/legal/`).
Stockfish no forma parte de esta distribución.

## Compilar

```sh
export JAVA_HOME=$HOME/android-dev/toolchain/jdk-21.0.13.1+2
export ANDROID_HOME=$HOME/android-dev/sdk
./gradlew :app:assembleDebug
```

APK resultante: `app/build/outputs/apk/debug/app-debug.apk`.
Para fluidez real conviene una build release (`assembleRelease`, firmada); el debug de
Compose es notablemente más lento.

## Instalar en el teléfono

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n mdv.chess.app/.MainActivity
```

o `tools/run-phone.sh`.

## Pruebas

```sh
./gradlew :app:testDebugUnitTest   # 18 pruebas JUnit (motor, UCI, PGN, mate solver)
sh tools/core-check.sh            # 31 comprobaciones del núcleo + perft
```

## Verificar descarga

Antes de instalar, comprueba que el APK descargado es el mismo publicado en el
[Release](https://github.com/Mishifurottem/mdv-chess/releases/tag/v0.3.0-alpha):

```sh
# Integridad (el archivo es idéntico bit a bit al publicado)
sha256sum -c MDV-Chess-0.3.0-alpha-release.apk.sha256

# Autenticidad (firmado con la clave de release del proyecto)
apksigner verify --print-certs MDV-Chess-0.3.0-alpha-release.apk
```

Si el SHA-256 no coincide o la firma no es válida, no instales el APK.

## Créditos

Mishifu.
