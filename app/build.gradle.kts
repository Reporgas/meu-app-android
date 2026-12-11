plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.meuapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.meuapp"
        minSdk = 24
        targetSdk = 34
        versionCode = 23
        versionName = "1.7.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Assinatura estável (v1.7.3): a keystore de release vive só nos
    // GitHub Actions Secrets e chega por variável de ambiente no runner.
    // Sem ela, o build de release FALHA — nunca gera assinatura nova em
    // silêncio, porque assinatura diferente faz o Android recusar a
    // atualização por cima e o Gustavo perde chaves, histórico e memória
    // ao desinstalar. Ver docs/ASSINATURA_BACKUP_E_CONTA.md.
    val releaseKeystorePath = System.getenv("SYNAPSE_RELEASE_KEYSTORE_FILE")
    val releaseKeystorePassword = System.getenv("SYNAPSE_RELEASE_KEYSTORE_PASSWORD")
    val releaseKeyAlias = System.getenv("SYNAPSE_RELEASE_KEY_ALIAS")
    val releaseKeyPassword = System.getenv("SYNAPSE_RELEASE_KEY_PASSWORD")
    val hasReleaseSigning = listOf(
        releaseKeystorePath, releaseKeystorePassword, releaseKeyAlias, releaseKeyPassword
    ).all { !it.isNullOrBlank() }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")

    implementation(platform("androidx.compose:compose-bom:2024.10.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}

// Falha alto e claro se alguém pedir APK/AAB de release sem a assinatura
// estável. Testes e build debug continuam funcionando sem secret.
gradle.taskGraph.whenReady {
    val wantsReleaseArtifact = allTasks.any { task ->
        task.name in setOf("assembleRelease", "bundleRelease", "packageRelease")
    }
    if (wantsReleaseArtifact) {
        val missing = listOf(
            "SYNAPSE_RELEASE_KEYSTORE_FILE",
            "SYNAPSE_RELEASE_KEYSTORE_PASSWORD",
            "SYNAPSE_RELEASE_KEY_ALIAS",
            "SYNAPSE_RELEASE_KEY_PASSWORD"
        ).filter { System.getenv(it).isNullOrBlank() }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Assinatura estável ausente: faltam " + missing.joinToString(", ") +
                    ". Cadastre os GitHub Actions Secrets (ver docs/ASSINATURA_BACKUP_E_CONTA.md). " +
                    "O build de release não gera assinatura nova em silêncio."
            )
        }
    }
}
