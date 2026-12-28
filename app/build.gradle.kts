plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Real release signing comes from GitHub Actions secrets, injected as env vars
// by .github/workflows/build.yml. The keystore itself is never in the repo.
// When the variables are missing (local build / pull request from a fork),
// release falls back to the debug key so the project still builds.
val releaseKeystoreFile: String? = System.getenv("ANDROID_KEYSTORE_FILE")
val releaseKeystorePassword: String? = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val releaseKeyAlias: String? = System.getenv("ANDROID_KEY_ALIAS")
val releaseKeyPassword: String? = System.getenv("ANDROID_KEY_PASSWORD")
val hasReleaseSigning = !releaseKeystoreFile.isNullOrBlank() &&
    !releaseKeystorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

// Glasmio brings optional backend dependencies that this app never uses.
// Removing them keeps the release APK small; R8 drops the unreferenced code.
configurations.configureEach {
    exclude(group = "androidx.compose.material", module = "material-icons-extended")
    exclude(group = "io.github.nevodev", module = "sfcompose")
    exclude(group = "sh.calvin.reorderable", module = "reorderable")
}

android {
    namespace = "com.narezany.calculator"
    compileSdk { version = release(37) { minorApiLevel = 1 } }

    defaultConfig {
        applicationId = "com.narezany.calculator"
        minSdk = 31
        targetSdk = 37
        versionCode = 6
        versionName = "1.2.0-prerelease3"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystoreFile!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                storeType = "PKCS12"
            }
        }
    }

    buildTypes {
        debug {
            // Debug builds are signed with the local debug key so the APK can be installed directly.
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Signed with the real release key in CI; debug key is only a fallback.
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        // glasmio-icons ships ~75 MB of SF Symbols assets; the calculator has its own
        // Canvas glyphs, so skip them at asset-merge time instead of packaging them.
        ignoreAssetsPatterns += listOf(
            "!.svn", "!.git", "!.ds_store", "!*.scc", ".*", "<dir>_*",
            "!CVS", "!thumbs.db", "!picasa.ini", "!*~",
            "sfcompose", "*.sfc",
        )
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "assets/glasmio/sfcompose/**"
        }
        jniLibs {
            // Only the unused liquid-menu morph widget loads this JNI library;
            // the Kotlin fallback handles its absence gracefully.
            excludes += "**/libglasmio_liquid_menu_sdf.so"
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    // Compose BOM required by Glasmio 0.1.7 (Compose 1.12.1, Material 3 1.4.0).
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")

    // Real Glasmio Liquid Glass components: surfaces, controls, lists, sheets.
    implementation("io.github.neoruaa.glasmio:glasmio-ui:0.1.7")
    implementation("io.github.neoruaa.glasmio:glasmio-preference:0.1.7")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
