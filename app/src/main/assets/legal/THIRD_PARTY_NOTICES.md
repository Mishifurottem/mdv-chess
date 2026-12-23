# Avisos de terceros · MDVchess / ZYVRAX

MDVchess (ZYVRAX) se distribuye bajo **Apache-2.0** (`LICENSE`). Las dependencias y assets
de terceros incluidos usan licencias permisivas/compatibles (Apache-2.0, SIL OFL 1.1,
CC0 1.0 / dominio público) según evidencia en el repositorio. No se incluyen
componentes propietarios ni de código cerrado en la distribución.

Los textos de licencias relevantes están en el repositorio y parte de ellos se
empaquetan en el APK (ver secciones siguientes).

## Componentes incluidos en el APK / distribución

| Dependencia | Versión | Titular / origen | Licencia | Ubicación en fuente / APK |
|---|---|---|---|---|
| Inter | 4.001 (declarada) | The Inter Project Authors | **SIL OFL 1.1** | `app/src/main/res/font/inter.ttf`; APK: recurso de fuente + `assets/legal/Inter-OFL.txt` |
| JetBrains Mono | 2.211 (declarada) | The JetBrains Mono Project Authors | **SIL OFL 1.1** | `app/src/main/res/font/jetbrains_mono.ttf`; APK: recurso de fuente + `assets/legal/JetBrainsMono-OFL.txt` |
| Orbitron | sin versión declarada en repo | Matt McInerney (Google Fonts) | **SIL OFL 1.1** | `app/src/main/res/font/orbitron_*.ttf`; texto OFL: `app/src/main/assets/licenses/orbitron-OFL.txt`. |
| VT323 | sin versión declarada en repo | Peter Hull (Google Fonts) | **SIL OFL 1.1** | `app/src/main/res/font/vt323_regular.ttf`; texto OFL: `app/src/main/assets/licenses/vt323-OFL.txt`. |
| Cinzel | sin versión declarada en repo | Natanael Gama (Google Fonts) | **SIL OFL 1.1** | `app/src/main/res/font/cinzel_*.ttf`; texto OFL: `app/src/main/assets/licenses/cinzel-OFL.txt`. |
| Fredoka | sin versión declarada en repo | Milena Brandao / Hafontia (Google Fonts) | **SIL OFL 1.1** | `app/src/main/res/font/fredoka_*.ttf`; texto OFL: `app/src/main/assets/licenses/fredoka-OFL.txt`. |
| AndroidX / Jetpack Compose | Compose BOM 2024.12.01 (Compose 1.7.6, Material3 1.3.1, Activity 1.9.3, AppCompat 1.8.0) | Google / Android Open Source Project | **Apache-2.0** | Código compilado en el APK |
| AndroidX Room | 2.7.1 | Google / Android Open Source Project | **Apache-2.0** | Código compilado en el APK |
| androidx.sqlite | 2.5.0 | Google / Android Open Source Project | **Apache-2.0** | Código compilado en el APK |
| Kotlin stdlib | 2.0.21 | JetBrains | **Apache-2.0** | Código compilado en el APK |
| androidx.graphics `graphics-path` | 1.0.1 | Google | **Apache-2.0** | Librería nativa (`libandroidx.graphics.path.so`) |
| kotlinx-coroutines | 1.7.3 (Android / Core) | JetBrains | **Apache-2.0** | Código compilado en el APK |
| Guava `listenablefuture` | 1.0 | Google | **Apache-2.0** | Código compilado en el APK |
| JetBrains Annotations | 23.0.0 | JetBrains | **Apache-2.0** | Código compilado en el APK |

## Auditoría de dependencias (2026-12-20)

Comando: `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`.

El grafo resuelto son bibliotecas AndroidX (AppCompat, Activity, Lifecycle,
Compose BOM 2024.12.01, Room 2.7.1 + androidx.sqlite 2.5.0), Kotlin stdlib
2.0.21, kotlinx-coroutines 1.7.3, Guava `listenablefuture` 1.0 y JetBrains
Annotations 23.0.0. JUnit/Hamcrest/Robolectric solo existen en el classpath de
pruebas.

- **Sin** Firebase, Crashlytics, Google Analytics, Play Services ni ningún SDK
  de reporting, publicidad o rastreo.
- **Sin** clientes HTTP (OkHttp, Retrofit, Volley) en el grafo.
- Inventario exacto de versiones: `./gradlew :app:cyclonedxDirectBom` genera un
  SBOM CycloneDX (`app/build/reports/cyclonedx-direct/bom.json`).

## Sets de piezas (assets locales)

| Set | Origen (según licencia en repo) | Licencia | Ubicación |
|---|---|---|---|
| Sashité | https://sashite.dev/assets/chess/ | **CC0 1.0 Universal (dominio público)** | `app/src/main/assets/pieces/sashite/` + `app/src/main/assets/pieces/licenses/sashite.LICENSE.txt` |
| Livius | Dedicación/certificación dominio público (archivo de licencia en repo) | **Dominio público / CC0 dedication** (según archivo) | `app/src/main/assets/pieces/livius/` + `licenses/livius.LICENSE.txt` |
| Meridian | Dedicación/certificación dominio público (archivo de licencia en repo) | **Dominio público / CC0 dedication** (según archivo) | `app/src/main/assets/pieces/meridian/` + `licenses/meridian.LICENSE.txt` |
| Meridian Shaded | Dedicación/certificación dominio público (archivo de licencia en repo) | **Dominio público / CC0 dedication** (según archivo) | `app/src/main/assets/pieces/meridian_shaded/` + `licenses/meridian_shaded.LICENSE.txt` |

Nota de empaquetado: las licencias de piezas viven en `assets/pieces/licenses/`. El prefijo `_` hacía que AGP excluyera el directorio del APK (corregido el 2026-12-23); en el APK v12-beta no aparecían.

## Fuentes (SIL OFL 1.1)

Las fuentes se usan sin modificar. La OFL 1.1 permite uso, copia, fusión,
publicación, distribución y venta, siempre que se acompañen el aviso de copyright
y el texto de la licencia.

Textos/referencias en repo:
- `third_party/fonts/Inter-OFL.txt`
- `third_party/fonts/JetBrainsMono-OFL.txt`
- `app/src/main/assets/licenses/OFL-1.1.txt`
- `app/src/main/assets/licenses/FONTS_OFL.txt`

Copias observadas en APK v12-beta:
- `assets/legal/Inter-OFL.txt`
- `assets/legal/JetBrainsMono-OFL.txt`
- `assets/licenses/OFL-1.1.txt`
- `assets/licenses/FONTS_OFL.txt`

## Solo para desarrollo y pruebas (no se distribuyen en el APK)

| Componente | Versión | Licencia | Uso |
|---|---|---|---|
| Android Gradle Plugin | 8.7.3 | Apache-2.0 | Compilación |
| Kotlin Gradle Plugin / Compose Compiler | 2.0.21 | Apache-2.0 | Compilación |
| KSP | 2.0.21-1.0.28 | Apache-2.0 | Procesamiento de anotaciones (Room) |
| Gradle Wrapper | 8.11.1 | Apache-2.0 | Compilación |
| CycloneDX Gradle Plugin | 3.6.1 | Apache-2.0 | Generación de SBOM (solo build) |
| Kover | 0.9.11 | Apache-2.0 | Cobertura de tests (solo build) |
| JUnit | 4.13.2 | Eclipse Public License 1.0 | Pruebas unitarias |
| Hamcrest Core | 1.3 | BSD-3-Clause | Pruebas unitarias |
| Robolectric | 4.18.1 | MIT | Pruebas de BD en JVM |
| androidx.test:core | 1.7.0 | Apache-2.0 | Pruebas de BD en JVM |
| androidx.test:runner | 1.7.0 | Apache-2.0 | Pruebas instrumentadas |
| androidx.test.ext:junit | 1.3.0 | Apache-2.0 | Pruebas instrumentadas |

Las herramientas internas de compilación (por ejemplo `asm`, `protobuf-java`,
`trove4j` o `juniversalchardet`, algunas bajo licencias BSD/MPL/LGPL) forman parte
del entorno de build, no del APK ni del código fuente de la app.

## Licencia del proyecto

El código propio de MDVchess / ZYVRAX (incluido `app/libs/mdv-chess-core.jar` y el código
Kotlin de `app/src/main`) se distribuye bajo **Apache-2.0** (`LICENSE`). El texto
completo de la licencia se empaqueta en el APK como `assets/legal/APACHE-2.0.txt`.
