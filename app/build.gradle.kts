import java.security.MessageDigest
import org.cyclonedx.gradle.BaseCyclonedxTask
import org.cyclonedx.gradle.CyclonedxDirectTask
import org.cyclonedx.model.Component

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.kotlinCompose)
    alias(libs.plugins.cyclonedx)
    alias(libs.plugins.kover)
    alias(libs.plugins.ksp)
}

val appVersionCode = 16
val appVersionName = "mdv_chess_v16 gamma"

// Firma de release opcional por variables de entorno (el keystore nunca se commitea).
// Ver docs/BUILD.md → "Firma de release".
val releaseKeystorePath: String? = System.getenv("MDV_KEYSTORE_PATH")

// R8: desactivado por defecto hasta validarlo en dispositivo (ver docs/BUILD.md).
// Prueba explícita: ./gradlew :app:assembleRelease -Pmdv.enableR8=true
val enableR8 = providers.gradleProperty("mdv.enableR8").orNull == "true"

android {
    namespace = "mdv.chess.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "mdv.chess.app"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    signingConfigs {
        if (releaseKeystorePath != null) {
            create("release") {
                storeFile = file(releaseKeystorePath)
                storePassword = System.getenv("MDV_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("MDV_KEY_ALIAS")
                keyPassword = System.getenv("MDV_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = enableR8
            isShrinkResources = enableR8
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xskip-metadata-version-check")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests {
            // Robolectric necesita los assets fusionados (esquemas Room del respaldo).
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(files("libs/mdv-chess-core.jar"))
    implementation(libs.androidxAppcompat)
    implementation(platform(libs.androidxComposeBom))
    implementation(libs.androidxComposeFoundation)
    implementation(libs.androidxComposeUi)
    implementation(libs.androidxComposeUiGraphics)
    implementation(libs.androidxComposeMaterial3)
    implementation(libs.androidxComposeRuntime)
    implementation(libs.androidxComposeActivity)
    implementation(libs.androidxComposeUiToolingPreview)
    implementation(libs.roomRuntime)
    implementation(libs.roomKtx)
    ksp(libs.roomCompiler)
    testImplementation("junit:junit:4.13.2")
    testImplementation(libs.robolectric)
    testImplementation(libs.androidxTestCore)

    androidTestImplementation(libs.androidxTestCore)
    androidTestImplementation(libs.androidxTestExtJunit)
    androidTestImplementation(libs.androidxTestRunner)
}

// Métricas y reportes del compilador de Compose (opt-in).
// Uso: ./gradlew :app:assembleRelease -Pmdv.compose.metrics=true
// Salida: app/build/compose-metrics/ y app/build/compose-reports/ (no se commitea).
if (providers.gradleProperty("mdv.compose.metrics").orNull == "true") {
    composeCompiler {
        metricsDestination.set(layout.buildDirectory.dir("compose-metrics"))
        reportsDestination.set(layout.buildDirectory.dir("compose-reports"))
    }
}

// Room (KSP): esquemas exportados y versionados para poder auditar migraciones.
// Ver docs/ARCHITECTURE.md → "Persistencia".
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

// Match de Elo opcional: ./gradlew :app:testDebugUnitTest -Pmdv.elo.match=1
tasks.withType<Test>().configureEach {
    systemProperty("mdv.elo.match", providers.gradleProperty("mdv.elo.match").getOrElse("0"))
    systemProperty("mdv.elo.games", providers.gradleProperty("mdv.elo.games").getOrElse("30"))
    systemProperty("mdv.elo.target", providers.gradleProperty("mdv.elo.target").getOrElse("1600"))
}

// Los esquemas Room también se publican como assets de test para pruebas de migración.
android.sourceSets.getByName("test").assets.srcDir("$projectDir/schemas")

// Y en la app para poder migrar en temporal respaldos de esquemas antiguos.
android.sourceSets.getByName("main").assets.srcDir("$projectDir/schemas")

// La suite instrumentada también migra respaldos v1 en el dispositivo.
android.sourceSets.getByName("androidTest").assets.srcDir("$projectDir/schemas")

// SBOM (CycloneDX): inventario de lo que realmente entra en el APK.
// Generar con: ./gradlew :app:cyclonedxDirectBom
// Salida: app/build/reports/cyclonedx-direct/bom.{json,xml}
tasks.withType<BaseCyclonedxTask>().configureEach {
    projectType = Component.Type.APPLICATION
    includeBuildSystem = false
    // Sin número de serie aleatorio: el contenido depende solo del grafo resuelto.
    includeBomSerialNumber = false
    componentGroup = "mdv.chess.app"
    componentName = "mdv-chess"
    componentVersion = appVersionName
}

tasks.named<CyclonedxDirectTask>("cyclonedxDirectBom") {
    includeConfigs = listOf("releaseRuntimeClasspath")
    failOnUnresolvedDependencies = true
}

// SHA-256 del APK release (firmado o no) junto al propio APK.
// Uso: ./gradlew :app:sha256Release
tasks.register("sha256Release") {
    group = "verification"
    description = "Genera <apk>.sha256 del APK release en app/build/outputs/apk/release/."
    dependsOn("assembleRelease")
    doLast {
        val dir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
        val apk = dir.listFiles { f -> f.isFile && f.extension == "apk" }
            ?.maxByOrNull { it.lastModified() }
            ?: error("No hay APK release en $dir")
        val hex = MessageDigest.getInstance("SHA-256")
            .digest(apk.readBytes())
            .joinToString("") { "%02x".format(it) }
        val out = apk.parentFile.resolve("${apk.name}.sha256")
        out.writeText("$hex  ${apk.name}\n")
        logger.lifecycle("SHA-256: $hex")
    }
}

// Cobertura (Kover): el CI falla si baja del umbral.
// Cobertura medida 2026-12-18 (debug): 12.96 % de líneas -> umbral 10 %.
// Informe HTML: ./gradlew :app:koverHtmlReportDebug
kover {
    reports {
        // El código generado por Room/KSP no es código propio: no cuenta para el umbral.
        filters {
            excludes {
                classes("*_Impl*")
            }
        }
        variant("debug") {
            verify {
                rule {
                    minBound(10)
                }
            }
        }
    }
}
