<div align="center">

# MDV Chess

**Ajedrez para Android, 100 % local.**

<i>Independently Developed. Privacy First.</i>

<p>
  <a href="https://github.com/Mishifurottem/mdv-chess/releases/tag/v12-beta">
    <img src="https://img.shields.io/badge/Release-v12--beta-2ea44f?style=for-the-badge" alt="Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-Apache--2.0-blue?style=for-the-badge" alt="License Apache-2.0" />
  </a>
</p>

<img src="app/src/main/res/drawable/ic_launcher_photo.jpg" alt="MDV Chess" width="120" style="border-radius: 24px; margin: 10px 0;" />

</div>

## Tabla de contenido

- [Qué es](#qué-es)
- [Capturas](#capturas)
- [Lo que ofrezco](#lo-que-ofrezco)
- [Requisitos](#requisitos)
- [Descarga](#descarga)
- [Limitaciones](#limitaciones)
- [Documentación](#documentación)
- [Licencia](#licencia)

## Qué es

MDV Chess es una aplicación de ajedrez para Android que funciona de forma
completamente local: jugar, analizar, entrenar y guardar partidas sin cuentas ni
conexión.

## Sobre el desarrollador

### Identidad

| Campo | Valor |
|---|---|
| Nombre | **MDV Software** |
| Desarrollador | **Mishifu** |
| Rol | Independent Software Developer |
| Naturaleza | Proyecto independiente desarrollado individualmente |
| Filosofía | Privacy First |
| Lema | Independently Developed. Privacy First. |

MDV Chess fue concebido y desarrollado por una sola persona: **Mishifu**.
MDV Software es el nombre personal bajo el que se publican los proyectos; **no es
una empresa, corporación ni estudio con empleados**, y no representa a ningún equipo
de desarrollo.

### El desarrollador

Soy Mishifu, un desarrollador independiente **principiante**, en proceso de
aprendizaje. MDV Chess es un proyecto individual que representa una etapa de
aprendizaje y experimentación: construyo, pruebo y corrijo el software yo mismo.

- Acepto **críticas constructivas**, sugerencias y reportes de errores.
- Agradezco **contribuciones y colaboraciones externas**.
- Estoy dispuesto a **reconocer errores y mejorar**.

La forma de contacto es a través de los
[Issues del repositorio](https://github.com/Mishifurottem/mdv-chess/issues).

### Filosofía

- **Privacidad:** la información del usuario permanece bajo su control; se prioriza el procesamiento local.
- **Independencia:** software sin depender innecesariamente de infraestructuras externas o servicios propietarios.
- **Transparencia:** se documentan funcionalidades, limitaciones, dependencias, licencias y decisiones técnicas.
- **Autonomía digital:** uso sin cuentas obligatorias ni servicios remotos cuando la arquitectura lo permite.
- **Desarrollo continuo:** el software evoluciona; las características planeadas no se presentan como terminadas.

## Cambios v12 (beta)

- **Onboarding de primera ejecución**: asistente solo en la primera apertura (persistente), repetible desde Ajustes; navegación atrás/continuar/omitir/finalizar corregida; identidad visual monocroma.
- **Boot de arranque en frío**: pantalla de carga real (sin bloqueos artificiales), progreso suave (~17s), 2 mensajes según hora del sistema, animación de 3 cajones y transición al inicio; manejo de error con reintento.
- **Temas globales**: ampliación de presets (Negro/Blanco/Gris/Alto contraste, Claro/Oscuro/Gótico clásico) + modo Personalizado (base visual/piezas/tablero). Secciones colapsables en Ajustes.
- **Piezas**: nuevos sets locales (Sashité, Livius, Meridian, Meridian sombreado; CC0/dominio público) seleccionables en guía y Ajustes; movimiento de piezas ajustado a 1s.
- **Entrenar**: corregido el toque que seleccionaba pero no movía (callback/legales al tocar).
- **Sonidos**: recursos WAV locales para UI/boot; carga de boot en IO para no bloquear UI.
- **Estabilidad/seguridad**: `allowBackup=false`; endurecido arranque de motor UCI ante fallo de handshake; carga de puzzles en segundo plano; guardado de biblioteca más seguro (escritura temporal).

## Capturas

<div align="center">

<table style="width: 100%; max-width: 900px; border-collapse: collapse; margin: 10px auto;">
  <tbody>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_1.jpeg" target="_blank"><img src="capturas/imagen_1.jpeg" alt="Inicio" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Inicio</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_2.jpeg" target="_blank"><img src="capturas/imagen_2.jpeg" alt="Jugar" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Jugar</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_3.jpeg" target="_blank"><img src="capturas/imagen_3.jpeg" alt="Analizar" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Analizar</sub>
      </td>
    </tr>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_4.jpeg" target="_blank"><img src="capturas/imagen_4.jpeg" alt="Entrenar" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Entrenar</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_5.jpeg" target="_blank"><img src="capturas/imagen_5.jpeg" alt="Biblioteca" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Biblioteca</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_6.jpeg" target="_blank"><img src="capturas/imagen_6.jpeg" alt="Ajustes" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Ajustes</sub>
      </td>
    </tr>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_7.jpeg" target="_blank"><img src="capturas/imagen_7.jpeg" alt="Puzzle" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Puzzle</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_8.jpeg" target="_blank"><img src="capturas/imagen_8.jpeg" alt="Biblioteca" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Biblioteca</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_9.jpeg" target="_blank"><img src="capturas/imagen_9.jpeg" alt="Menú" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Menú</sub>
      </td>
    </tr>
    <tr>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_10.jpeg" target="_blank"><img src="capturas/imagen_10.jpeg" alt="Menú" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Menú</sub>
      </td>
      <td style="width: 33%; padding: 4px; text-align: center;">
        <a href="capturas/imagen_11.jpeg" target="_blank"><img src="capturas/imagen_11.jpeg" alt="Final" style="width: 100%; border: 1px solid #ddd; border-radius: 6px;" /></a><br><sub>Final</sub>
      </td>
      <td style="width: 33%;"></td>
    </tr>
  </tbody>
</table>

</div>

<a id="lo-que-ofrezco"></a>
<a id="lo-que-trae"></a>
<a id="funciones"></a>
## Lo que ofrezco

- **Jugar** — contra el motor o dos jugadores, color, 13 niveles de dificultad, reloj personalizable (minutos + incremento), deshacer, tablas y promoción.
- **Analizar** — importar PGN/FEN, navegar jugadas, evaluar con el motor, gráfico de evaluación y clasificación de jugadas.
- **Entrenar** — puzzles offline recomendados según tus partidas y tu precisión; validación de mate forzado, pista y racha.
- **Biblioteca** — partidas PGN y posiciones FEN persistentes, favoritos, importar/exportar/compartir y laboratorio de posiciones.
- **Ajustes** — temas, conjuntos de piezas, 14 tableros, coordenadas, flecha, vibración, motor y datos.
- **Motores** — MDV Engine (propio) y Rusha (ligero).
- **Privacidad** — sin cuentas, sin red y sin telemetría.

## Requisitos

- Android **8.0 (Oreo)** o superior (API 26+).

## Descarga

| Versión | APK | Descripción |
|---|---|---|
| **v9** (más nueva) | `MDV-Chess-v9.apk` | Últimos cambios en prueba. |
| **v8** | `MDV-Chess-v8.apk` | Versión estable aprobada. No recibe parches. |
| **v7** | `MDV-Chess-v7.apk` | Versión anterior. |

Los números `vN` son el `versionCode` del APK. Los arreglos se acumulan solo en la
versión más nueva (en prueba); cuando una build queda verificada se aprueba como
estable y la anterior deja de actualizarse.

Descarga desde la página de [Releases](https://github.com/Mishifurottem/mdv-chess/releases/tag/v12-beta) e instálalo en tu dispositivo.

### Verificar descarga

```sh
# Integridad (elige el .sha256 del APK descargado)
sha256sum -c MDV-Chess-v8.apk.sha256

# Autenticidad (firma del APK)
apksigner verify --print-certs MDV-Chess-v8.apk
```

Si la verificación falla, no instales el archivo.

## Limitaciones

- Versión **alpha**: puede haber errores y cambios incompatibles.
- Proyecto de **una sola persona**, mantenido en tiempo libre.
- La fuerza del bot por nivel **no está calibrada** en Elo.
- El detalle de lo verificado y lo pendiente está en [docs/STATUS.md](docs/STATUS.md).

## Documentación

| Documento | Contenido |
|---|---|
| [docs/ABOUT.md](docs/ABOUT.md) | Identidad del desarrollador y filosofía |
| [docs/PRIVACY.md](docs/PRIVACY.md) | Política técnica de privacidad |
| [docs/STATUS.md](docs/STATUS.md) | Estado técnico verificado del proyecto |
| [ROADMAP.md](ROADMAP.md) | Hoja de ruta |
| [CHANGELOG.md](CHANGELOG.md) | Historial de cambios |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Cómo reportar, proponer o colaborar |
| [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) | Licencias y atribuciones de terceros |

## Licencia

Distribuido bajo la licencia [Apache-2.0](LICENSE). Los avisos de terceros están en
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) y dentro del APK en `assets/legal/`.

---

<div align="center">
  <sub>Desarrollado por <strong>Mishifu</strong> · <strong>MDV Software</strong></sub>
</div>
