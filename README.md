<div align="center">

# MDVchess

**Ajedrez para Android, 100 % local.**

<i>Independently Developed. Privacy First.</i>

<p>
  <a href="https://github.com/Mishifurottem/mdv-chess/releases/tag/v12-beta">
    <img src="https://img.shields.io/badge/Release-v12--beta-2ea44f?style=for-the-badge" alt="Release v12-beta" />
  </a>
  <img src="https://img.shields.io/badge/Dev-v16--gamma-blue?style=for-the-badge" alt="Dev v16-gamma" />
  <img src="https://img.shields.io/badge/Tests-436%20passing-brightgreen?style=for-the-badge" alt="Tests" />
  <img src="https://img.shields.io/badge/Coverage-13%25%2B-yellow?style=for-the-badge" alt="Coverage" />
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-Apache--2.0-blue?style=for-the-badge" alt="License Apache-2.0" />
  </a>
  <a href="https://github.com/Mishifurottem/mdv-chess/actions/workflows/android-build.yml">
    <img src="https://github.com/Mishifurottem/mdv-chess/actions/workflows/android-build.yml/badge.svg" alt="Android Build" />
  </a>
</p>

<img src="app/src/main/res/drawable-nodpi/ic_launcher_photo.jpg" alt="MDVchess" width="120" style="border-radius: 24px; margin: 10px 0;" />

</div>

## Tabla de contenido

- [Qué es](#qué-es)
- [Lo que ofrezco](#lo-que-ofrezco)
- [Capturas](#capturas)
- [Requisitos](#requisitos)
- [Descarga](#descarga)
- [Limitaciones](#limitaciones)
- [Sobre el desarrollador](#sobre-el-desarrollador)
- [Cambios v16 (gamma)](#cambios-v16-gamma--en-desarrollo)
- [Cambios v12 (beta)](#cambios-v12-beta)
- [Documentación](#documentación)
- [English](#english)
- [Licencia](#licencia)

## Qué es

MDVchess es una aplicación de ajedrez para Android que funciona de forma
completamente local: jugar, analizar, entrenar y guardar partidas sin cuentas ni
conexión. No declara el permiso `INTERNET`.

## Lo que ofrezco

- **Jugar** — contra el motor o dos jugadores, color, 13 niveles de dificultad, reloj personalizable (minutos + incremento), deshacer, tablas y promoción.
- **Analizar** — importar PGN/FEN, navegar jugadas, evaluar con el motor, gráfico de evaluación y clasificación de jugadas.
- **Entrenar** — puzzles offline recomendados según tus partidas y tu precisión; validación de mate forzado, pista y racha.
- **Biblioteca** — partidas PGN y posiciones FEN persistentes, favoritos, importar/exportar/compartir, laboratorio de posiciones y colección de gatos.
- **Gatos** (Biblioteca → Gatos) — la camada se presenta poco a poco: un gato nuevo cada pocas partidas, rival rotativo que se adapta a tu estilo y ánimo persistente.
- **Interfaz** — cinta panorámica continua entre módulos, tema Botánico (Plant UI) con plantas que crecen y se retiran en pasos de stop-motion, y pantalla de carga que precompone la interfaz.
- **Ajustes** — temas, conjuntos de piezas, 20 tableros, coordenadas, flecha, vibración, motor y datos.
- **Motores** — MDV Engine (propio) y Rusha (ligero).
- **Privacidad verificable** — sin cuentas, sin permiso `INTERNET`, sin tráfico en claro y sin telemetría.

## Capturas

> Capturas de `0.3.0-alpha`; pendientes de actualizar para `v12-beta`.

<div align="center">

<table style="width: 100%; max-width: 900px; border-collapse: collapse; margin: 10px auto;">
  <tbody>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/01-inicio.jpeg" target="_blank"><img src="capturas/01-inicio.jpeg" alt="MDVchess: pantalla de inicio" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Inicio</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/02-jugar.jpeg" target="_blank"><img src="capturas/02-jugar.jpeg" alt="MDVchess: pantalla de juego" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Jugar</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/03-analizar.jpeg" target="_blank"><img src="capturas/03-analizar.jpeg" alt="MDVchess: pantalla de análisis" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Analizar</sub>
      </td>
    </tr>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/04-entrenar.jpeg" target="_blank"><img src="capturas/04-entrenar.jpeg" alt="MDVchess: pantalla de entrenamiento" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Entrenar</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/05-biblioteca-1.jpeg" target="_blank"><img src="capturas/05-biblioteca-1.jpeg" alt="MDVchess: análisis con gráfico de evaluación" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Análisis · evaluación</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/06-ajustes.jpeg" target="_blank"><img src="capturas/06-ajustes.jpeg" alt="MDVchess: ajustes" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Ajustes</sub>
      </td>
    </tr>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/07-puzzle.jpeg" target="_blank"><img src="capturas/07-puzzle.jpeg" alt="MDVchess: puzzle en juego" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Puzzle en juego</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/08-biblioteca-2.jpeg" target="_blank"><img src="capturas/08-biblioteca-2.jpeg" alt="MDVchess: biblioteca" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Biblioteca</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/09-menu-1.jpeg" target="_blank"><img src="capturas/09-menu-1.jpeg" alt="MDVchess: estación de ajedrez" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Inicio · estación</sub>
      </td>
    </tr>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/10-menu-2.jpeg" target="_blank"><img src="capturas/10-menu-2.jpeg" alt="MDVchess: nueva partida" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Jugar · nueva partida</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/11-final-partida.jpeg" target="_blank"><img src="capturas/11-final-partida.jpeg" alt="MDVchess: final de partida" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Final de partida</sub>
      </td>
    </tr>
  </tbody>
</table>

</div>

## Requisitos

- Android **8.0 (Oreo)** o superior (API 26+).
- Para compilar: JDK 17+ y Android SDK 36:
  ```sh
  ./gradlew :app:assembleDebug
  ```
  Proceso completo en [docs/BUILD.md](docs/BUILD.md).

## Descarga

| Versión | APK | Descripción |
|---|---|---|
| **mdv_chess_v16 gamma** (publicada) | `MDV-Chess-v16-gamma-release.apk` | `versionCode 16`. Ecosistema felino, diálogos Undertale, sonidos 8-bit, burbuja verde, modo +18. |
| **v12-beta** (anterior) | `MDV-Chess-v12-beta.apk` | Pre-release en prueba. Últimos cambios. |
| anteriores | ver [Releases](https://github.com/Mishifurottem/mdv-chess/releases) | Versiones previas; solo la última recibe parches. |

Los números `vN` son el `versionCode` del APK. Los arreglos se acumulan solo en la
versión más nueva (en prueba); cuando una build queda verificada se aprueba y la
anterior deja de actualizarse.

Descarga desde la página de [Releases](https://github.com/Mishifurottem/mdv-chess/releases/tag/v12-beta) e instálalo en tu dispositivo.

> **Continuidad de datos:** `allowBackup=false` desactiva la copia de seguridad del
> sistema, y una firma de APK distinta obliga a desinstalar antes de instalar:
> desinstalar borra biblioteca, estadísticas y ajustes. Exporta tu biblioteca
> antes y conserva el keystore de release. Ver [docs/BUILD.md](docs/BUILD.md).

### Verificar descarga

```sh
# Integridad (descarga también el .sha256 de la release)
sha256sum -c MDV-Chess-v12-beta.apk.sha256

# Autenticidad (firma del APK)
apksigner verify --print-certs MDV-Chess-v12-beta.apk
```

Si la verificación falla, no instales el archivo.

## Limitaciones

- Versión **beta (pre-release)**: puede haber errores y cambios incompatibles.
- Proyecto de **una sola persona**, mantenido en tiempo libre.
- La fuerza del bot por nivel **no está calibrada** en Elo.
- El detalle de lo verificado y lo pendiente está en [docs/STATUS.md](docs/STATUS.md).

## Sobre el desarrollador

Proyecto independiente de **MDVchess / Osis**, mantenido por **mishifu**
([@Mishifurottem](https://github.com/Mishifurottem)): una sola persona, sin
empresa ni equipo, con filosofía *Privacy First*. Identidad, filosofía y forma
de contacto completas en [docs/ABOUT.md](docs/ABOUT.md).

## Cambios v16 (gamma) — en desarrollo

Ecosistema felino en producción: 594 diálogos con personalidad por gato (estilo
comedia negra), diálogos Undertale (typewriter + blip 8-bit por gato), selector
de rival con desbloqueo real, burbuja verde sobre el tablero, modo +18 en Ajustes.
Corrección de causa raíz del tablero (jugadas legales contra la posición viva).
Tema Botánico (Dark/White) con 23 temas heredados ocultos. 24 SFX propios.
Preparación para lanzamiento: licencia Apache-2.0, CI/CD, PRIVACY.md, SBOM.
Detalle completo por versión en [CHANGELOG.md](CHANGELOG.md).

## Cambios v12 (beta)

Onboarding persistente, arranque en frío, temas globales, nuevos sets de piezas,
correcciones en Entrenar y endurecimiento de estabilidad/seguridad. Detalle
completo por versión en [CHANGELOG.md](CHANGELOG.md).

## Contribuir

¿Quieres contribuir? Lee [CONTRIBUTING.md](CONTRIBUTING.md) para el flujo de
trabajo, reglas del proyecto y estilo de código. Para reportar bugs, usa la
plantilla de issue. Para vulnerabilidades, sigue [SECURITY.md](SECURITY.md).

## Documentación

| Documento | Contenido |
|---|---|
| [docs/ABOUT.md](docs/ABOUT.md) | Identidad del desarrollador y filosofía |
| [docs/PRIVACY.md](docs/PRIVACY.md) | Política técnica de privacidad |
| [SECURITY.md](SECURITY.md) | Cómo reportar vulnerabilidades y versiones soportadas |
| [docs/VISION.md](docs/VISION.md) | Principios, panorama de privacidad y camino estratégico |
| [docs/STATUS.md](docs/STATUS.md) | Estado técnico verificado del proyecto |
| [docs/BUILD.md](docs/BUILD.md) | Compilación fijada, SBOM y verificación de APK |
| [ROADMAP.md](ROADMAP.md) | Hoja de ruta |
| [CHANGELOG.md](CHANGELOG.md) | Historial de cambios |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Cómo reportar, proponer o colaborar |
| [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) | Licencias y atribuciones de terceros |

Las herramientas de `tools/` (verificación de APK, núcleo sin Gradle,
importación de puzzles y despliegue por ADB) están documentadas en
[docs/BUILD.md](docs/BUILD.md#herramientas-del-repo-tools).

## English

MDVchess is a fully offline chess app for Android by MDVchess / Osis
(independent developer), released under Apache-2.0. Privacy-first: no account,
no `INTERNET` permission, no telemetry.

- **Play** against the engine or two players, 13 difficulty levels, custom clock.
- **Analyze** PGN/FEN positions with engine evaluation.
- **Train** with offline puzzles; **Library** for games, positions and your cat
  collection stored locally.
- **Cats:** the roster is introduced gradually, with a rotating rival that
  adapts to your play style. 594 dialogues with personality per cat (Undertale
  style typewriter + 8-bit blip). Green speech bubble over the board. +18 mode.
- **UI:** continuous panoramic ribbon between modules and a botanical "Plant UI"
  theme with reversible stop-motion plant growth.
- Engines: MDV Engine (own) and Rusha (lightweight).
- **Requirements:** Android 8.0+ (API 26+).
- **Download:** [GitHub Releases](https://github.com/Mishifurottem/mdv-chess/releases/tag/v12-beta).
  Verify with `sha256sum -c` and `apksigner verify` before installing.
- **Build:** JDK 17+ and Android SDK 36; `./gradlew :app:assembleDebug`.
  See [docs/BUILD.md](docs/BUILD.md).
- **Privacy:** [docs/PRIVACY.md](docs/PRIVACY.md) · **Security:** [SECURITY.md](SECURITY.md).

**Limitations:** beta (pre-release), unstable and subject to incompatible
changes; single-person project; bot strength is not Elo-calibrated. Backups are
disabled (`allowBackup=false`) and a different APK signature forces a reinstall,
which erases the local library, stats and settings - export your library first
and keep the release keystore.

The documentation is written in Spanish; English issues and contributions are
welcome.

## Licencia

Distribuido bajo la licencia [Apache-2.0](LICENSE). Los avisos de terceros están en
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) y dentro del APK en `assets/legal/`.

---

<div align="center">
  <sub>Desarrollado por <strong>MDVchess</strong> · <strong>Osis</strong></sub>
  <br><br>
  <sub>🎄 Feliz Navidad a todos · Merry Christmas to all 🎄</sub>
</div>
