import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.aboutlibraries)
}

// Signatur für Release-Builds: lokal aus keystore.properties (nicht im Repo, siehe
// scripts/create-keystore.sh), in der GitHub-Action aus Umgebungsvariablen. Fehlt beides,
// entsteht eine unsignierte APK.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use(::load)
}

fun signingValue(property: String, environment: String): String? =
    keystoreProperties.getProperty(property) ?: providers.environmentVariable(environment).orNull

android {
    namespace = "de.urbalarm"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "de.urbalarm"
        minSdk = 33
        targetSdk = 36
        versionCode = 3
        versionName = "0.1.2"
    }

    signingConfigs {
        create("release") {
            signingValue("storeFile", "URBALARM_KEYSTORE_FILE")?.let { path ->
                storeFile = file(path)
                storePassword = signingValue("storePassword", "URBALARM_KEYSTORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "URBALARM_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "URBALARM_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release").takeIf { it.storeFile != null }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        // Eine Test-JVM mit begrenztem Speicher, Robolectric braucht sonst schnell mehrere GB
        unitTests.all {
            it.maxHeapSize = "1g"
            it.maxParallelForks = 1
            // Die App zielt auf Java 17, einige Bibliotheken (AboutLibraries) sind aber für Java 21
            // kompiliert. Auf dem Gerät übersetzt D8 sie, die Test-JVM muss sie direkt laden können.
            it.javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
        }
    }
}

kotlin {
    jvmToolchain(17)
}

ksp {
    // Room legt das Schema ab, damit spätere Migrationen nachvollziehbar bleiben
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(libs.datastore.preferences)
    implementation(libs.zxing.core)
    implementation(libs.glance.appwidget)
    implementation(libs.aboutlibraries.compose)
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    debugImplementation(libs.compose.ui.test.manifest)
}

// Für die Release-Skripte: gibt die aktuelle Versionsnummer aus
val appVersionName = android.defaultConfig.versionName
tasks.register("printVersionName") {
    val version = appVersionName
    doLast { println(version) }
}
