# Compilación y verificación

Proceso para compilar MDVchess de forma determinista y comprobar que el APK
es lo que dice ser.

## Toolchain fijado

Las versiones exactas viven en sus archivos canónicos (no se duplican valores a
mano más de lo necesario):

| Herramienta | Versión | Dónde se fija |
|---|---|---|
| Gradle | 8.11.1 | `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin | 8.7.3 | `gradle/libs.versions.toml` |
| Kotlin / Compose Compiler | 2.0.21 | `gradle/libs.versions.toml` |
| Room / KSP | 2.7.1 / 2.0.21-1.0.28 | `gradle/libs.versions.toml` |
| Compose BOM | 2024.12.01 | `gradle/libs.versions.toml` |
| CycloneDX Gradle Plugin | 3.6.1 | `gradle/libs.versions.toml` |
| JDK de build | 17+ (probado 21.0.13.1+2) | `JAVA_HOME`; bytecode de la app: Java 17 |
| Android SDK | compileSdk/targetSdk 36, minSdk 26 | `app/build.gradle.kts` |
| Build-tools | 36.0.0 (probado) | SDK instalado |

Requisitos:

- JDK 17 o superior con `JAVA_HOME` apuntando a él.
- Android SDK con `platforms/android-36` y `build-tools/36.0.0`.
- Conexión solo la primera vez, para que Gradle descargue dependencias.

No se fija `org.gradle.java.home` en `gradle.properties`: es una ruta de cada
máquina. Exporta el entorno:

```sh
export JAVA_HOME=/ruta/a/jdk-21
export ANDROID_HOME=/ruta/a/Android/Sdk
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/build-tools/36.0.0:$PATH"
```

## Compilar

```sh
# Debug + tests unitarios
./gradlew :app:assembleDebug :app:testDebugUnitTest

# Cobertura (falla si baja del 10 % de líneas en debug)
./gradlew :app:koverVerifyDebug
./gradlew :app:koverHtmlReportDebug   # informe en app/build/reports/kover/

# Release (APK sin firmar; se firma aparte)
./gradlew :app:assembleRelease

# SHA-256 del APK release junto al APK
./gradlew :app:sha256Release
```

Salidas:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

## Firma de release

El keystore **nunca** se commitea. La firma es opcional y se activa por variables
de entorno:

| Variable | Valor |
|---|---|
| `MDV_KEYSTORE_PATH` | Ruta al `.jks` |
| `MDV_KEYSTORE_PASSWORD` | Contraseña del keystore |
| `MDV_KEY_ALIAS` | Alias de la clave |
| `MDV_KEY_PASSWORD` | Contraseña de la clave |

Sin esas variables, `:app:assembleRelease` produce
`app-release-unsigned.apk`; con ellas, `app-release.apk` firmado.

En CI (`.github/workflows/android-release.yml`, al empujar un tag `v*` o
`mdv_chess_*`) se usan estos secretos del repositorio:

| Secreto | Contenido |
|---|---|
| `MDV_KEYSTORE_BASE64` | `base64 -w0 mdv-chess-release.jks` |
| `MDV_KEYSTORE_PASSWORD` | Contraseña del keystore |
| `MDV_KEY_ALIAS` | Alias de la clave |
| `MDV_KEY_PASSWORD` | Contraseña de la clave |

El tag debe coincidir con `appVersionName` (`app/build.gradle.kts`) una vez
normalizado: git no admite espacios en un tag, así que `mdv_chess_v16 gamma`
corresponde al tag `mdv_chess_v16-gamma`. El workflow firma, verifica el APK,
genera el `.sha256` y sube APK + checksum + SBOM a la release.

## R8 / minificación

**Desactivado por defecto.** R8 reduce el APK de ~9,3 MB a ~3,3 MB, pero no se
activa hasta validarlo en un dispositivo real:

```sh
# Build minificado de prueba
./gradlew :app:assembleRelease -Pmdv.enableR8=true

# Evidencia estática ya recogida (2026-12-19):
# - compila y genera APK con R8 + shrinkResources;
# - MainActivity y clases mdv.chess.* sobreviven (apkanalyzer);
# - no hay reflexión en app/src/main/java (Class.forName/getDeclaredMethod).
```

Riesgo restante: R8 puede romper algo solo visible en runtime; falta instalar y
recorrer la app. Solo después de esa prueba se cambiará el valor por defecto.
Reglas propias en `app/proguard-rules.pro`.

## ABIs soportadas

El APK empaqueta `libandroidx.graphics.path.so` para `arm64-v8a`,
`armeabi-v7a`, `x86` y `x86_64` (motores propios son JVM, no nativos). Con
`minSdk 26` todas están soportadas:

```sh
aapt2 dump badging app-debug.apk | grep native-code
unzip -l app-debug.apk | grep '\.so$'
```

## Verificar un APK

Script incluido: `tools/verify-apk.sh [ruta.apk]`.

```sh
./tools/verify-apk.sh app/build/outputs/apk/debug/app-debug.apk
```

Equivale a:

```sh
# Integridad
sha256sum app-debug.apk

# Permisos (la app no debe declarar INTERNET)
aapt2 dump permissions app-debug.apk
# Método alternativo sobre el manifiesto fusionado:
apkanalyzer manifest print app-debug.apk | grep -i 'uses-permission'

# Firma (solo si está firmado)
apksigner verify --print-certs app-debug.apk
```

Para una release descargada, verifica el hash con el `.sha256` publicado:

```sh
sha256sum -c MDV-Chess-<versión>.apk.sha256
```

## SBOM (CycloneDX)

Inventario exacto de las dependencias que entran en el APK:

```sh
./gradlew :app:cyclonedxDirectBom
sha256sum app/build/reports/cyclonedx-direct/bom.json
```

Salidas: `app/build/reports/cyclonedx-direct/bom.json` y `bom.xml`.

El SBOM no incluye número de serie aleatorio ni referencia al sistema de CI, así
que su contenido (componentes, versiones y hashes) es idéntico para el mismo
commit. La única diferencia entre ejecuciones es `metadata.timestamp`, que el
plugin 3.6.1 todavía no permite fijar; para comparar dos SBOM:

```sh
python3 -c 'import json,sys; d=json.load(open(sys.argv[1])); d["metadata"].pop("timestamp",None); print(json.dumps(d,sort_keys=True))' \
  app/build/reports/cyclonedx-direct/bom.json | sha256sum
```

## Oráculos usados en los tests

- **Perft**: conteos publicados de la suite estándar (posición inicial,
  Kiwipete y posiciones 3-5 de <https://www.chessprogramming.org/Perft_Results>).
- **PGN**: los FEN finales esperados de `PgnRegressionTest` se calcularon con
  python-chess 2.0.0, un oráculo independiente del núcleo del proyecto.

## Reproducibilidad: qué se puede garantizar

Fijado en el repo: Gradle (wrapper), AGP, Kotlin, Compose BOM, plugin SBOM y
versiones de dependencias vía SBOM. El SBOM y los artefactos intermedios son
deterministas para el mismo commit y toolchain.

Un APK **byte a byte idéntico** requiere además:

- el mismo JDK exacto y el mismo `build-tools` del SDK;
- la misma clave de firma (la clave debug se genera por máquina);
- el mismo sistema operativo y rutas de build.

Por eso, para comparar dos compilaciones:

1. Compara el APK **sin firmar** (`app-release-unsigned.apk`) o firma ambas con
   la misma clave.
2. Compara hashes del SBOM antes que el hash del APK firmado.
3. Si los hashes difieren, compara `aapt2 dump permissions`, `apksigner verify
   --print-certs` y el listado `unzip -l` para localizar la diferencia.

Un hash distinto no implica por sí solo un APK malicioso; sí exige explicar la
diferencia (JDK, SDK, firma, rutas) antes de confiar en él.

## Herramientas del repo (`tools/`)

| Herramienta | Uso |
|---|---|
| `tools/verify-apk.sh` | Hash, permisos (sin INTERNET) y firma de un APK |
| `tools/core-check.sh` + `tools/core-test/CoreTest.java` | Verifica el núcleo `mdv-chess-core.jar` sin Gradle (perft, reglas, PGN) |
| `tools/import-lichess-puzzles.py` | Importa puzzles CC0 de Lichess a `assets/puzzles/` |
| `tools/run-phone.sh` | Compila, instala y ejecuta en el dispositivo por ADB |
