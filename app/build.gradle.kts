plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.kotlinCompose)
}

android {
    namespace = "mdv.chess.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "mdv.chess.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "0.3.0-alpha"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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
    testImplementation("junit:junit:4.13.2")
}
