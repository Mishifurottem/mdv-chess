# Avisos de terceros · MDV Chess

MDV Chess se distribuye bajo **Apache-2.0** (`LICENSE`). Todas las dependencias
incluidas en la app usan licencias permisivas compatibles: Apache-2.0, MIT y
SIL Open Font License 1.1. No hay componentes propietarios, de código cerrado ni
con cláusulas copyleft en la distribución.

Los textos completos de las licencias viajan también dentro del APK, en
`assets/legal/`.

## Componentes incluidos en el APK

| Dependencia | Versión | Titular | Licencia | Ubicación |
|---|---|---|---|---|
| Calvin (motor y red NNUE) | 6.1.1 | Dan Kelsey | **MIT** | `assets/calvin/` (modificado para Android) |
| Inter | 4.001 | The Inter Project Authors | **SIL OFL 1.1** | `res/font/inter.ttf` |
| JetBrains Mono | 2.211 | The JetBrains Mono Project Authors | **SIL OFL 1.1** | `res/font/jetbrains_mono.ttf` |
| AndroidX / Jetpack Compose | Compose BOM 2024.12.01 (Compose 1.7.6, Material3 1.3.1, Activity 1.9.3, AppCompat 1.7.0) | Google / Android Open Source Project | **Apache-2.0** | Código compilado en el APK |
| Kotlin stdlib | 2.0.21 | JetBrains | **Apache-2.0** | Código compilado en el APK |
| androidx.graphics `graphics-path` | 1.0.1 | Google | **Apache-2.0** | Librería nativa (`libandroidx.graphics.path.so`) |
| kotlinx-coroutines | 1.7.3 (Android / Core) | JetBrains | **Apache-2.0** | Código compilado en el APK |
| Guava `listenablefuture` | 1.0 | Google | **Apache-2.0** | Código compilado en el APK |
| JetBrains Annotations | 23.0.0 | JetBrains | **Apache-2.0** | Código compilado en el APK |

### Detalle de Calvin

- Fuente: <https://github.com/kelseyde/calvin-chess-engine> (tag 6.1.1), licencia MIT.
- La red `calvin1024_8b.nnue` proviene del mismo repositorio y queda cubierta por su
  licencia MIT.
- Modificaciones para Android documentadas en `third_party/calvin/MODIFICATIONS.md`.
- Copia de la licencia MIT: `third_party/calvin/LICENSE` y `assets/calvin/LICENSE`.

### Detalle de las fuentes (SIL OFL 1.1)

Se usan sin modificar, incrustadas en la app. La OFL 1.1 permite uso, copia,
fusión, publicación, distribución y venta, siempre que se acompañen el aviso de
copyright y el texto de la licencia. Textos completos:

- `third_party/fonts/Inter-OFL.txt`
- `third_party/fonts/JetBrainsMono-OFL.txt`
- Copias en el APK: `assets/legal/Inter-OFL.txt` y `assets/legal/JetBrainsMono-OFL.txt`.

## Solo para desarrollo y pruebas (no se distribuyen en el APK)

| Componente | Versión | Licencia | Uso |
|---|---|---|---|
| Android Gradle Plugin | 8.7.3 | Apache-2.0 | Compilación |
| Kotlin Gradle Plugin / Compose Compiler | 2.0.21 | Apache-2.0 | Compilación |
| Gradle Wrapper | 8.11.1 | Apache-2.0 | Compilación |
| JUnit | 4.13.2 | Eclipse Public License 1.0 | Pruebas unitarias |
| Hamcrest Core | 1.3 | BSD-3-Clause | Pruebas unitarias |

Las herramientas internas de compilación (por ejemplo `asm`, `protobuf-java`,
`trove4j` o `juniversalchardet`, algunas bajo licencias BSD/MPL/LGPL) forman parte
del entorno de build, no del APK ni del código fuente de la app.

## Licencia del proyecto

El código propio de MDV Chess (incluido `app/libs/mdv-chess-core.jar` y el código
Kotlin de `app/src/main`) se distribuye bajo **Apache-2.0** (`LICENSE`).
