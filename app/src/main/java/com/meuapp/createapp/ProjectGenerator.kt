package com.meuapp.createapp

import android.content.Context
import java.io.File

data class GeneratedProject(
    val appName: String,
    val packageName: String,
    val directory: File,
    val files: List<String>
)

/**
 * "Create app" mode.
 *
 * Generates a minimal, compilable Android project (starter files plus the
 * same cloud-build workflow pattern Synapse itself uses) and saves it on
 * the phone. The phone does not compile apps by itself: the in-app steps
 * explain how to send the project to GitHub so the cloud build creates
 * the APK. Nothing here claims otherwise.
 */
class ProjectGenerator(private val context: Context) {

    fun generate(appName: String, packageName: String, description: String): GeneratedProject {
        val slug = appName.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifEmpty { "meu-app" }
        val pkgPath = packageName.replace('.', '/')
        val dir = File(context.filesDir, "generated-apps/$slug").apply { mkdirs() }

        val files = linkedMapOf<String, String>(
            "README.md" to readme(appName, description, slug),
            "build.gradle.kts" to rootBuildGradle(),
            "settings.gradle.kts" to settingsGradle(appName),
            "gradle.properties" to "org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8\nandroid.useAndroidX=true\nkotlin.code.style=official\n",
            "gradle/wrapper/gradle-wrapper.properties" to wrapperProperties(),
            ".gitignore" to "*.iml\n.gradle\n/local.properties\n/.idea/\n/build\n/app/build\n",
            ".github/workflows/build-apk.yml" to workflow(slug),
            "app/build.gradle.kts" to appBuildGradle(packageName),
            "app/proguard-rules.pro" to "# No custom ProGuard rules needed (minify is off).\n",
            "app/src/main/AndroidManifest.xml" to manifest(packageName, appName),
            "app/src/main/java/$pkgPath/MainActivity.kt" to mainActivity(packageName, appName, description),
            "app/src/main/res/values/strings.xml" to
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n    <string name=\"app_name\">$appName</string>\n</resources>\n",
            "app/src/main/res/values/themes.xml" to
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n    <style name=\"Theme.App\" parent=\"android:Theme.Material.NoActionBar\">\n        <item name=\"android:statusBarColor\">#0B0D12</item>\n    </style>\n</resources>\n"
        )
        files.forEach { (path, content) ->
            val file = File(dir, path)
            file.parentFile?.mkdirs()
            file.writeText(content)
        }
        return GeneratedProject(appName, packageName, dir, files.keys.toList())
    }

    private fun readme(appName: String, description: String, slug: String): String = """
        # $appName

        $description

        Projeto gerado pelo Synapse no celular. O celular não compila apps sozinho.

        ## Como compilar na nuvem e instalar

        1. Crie um repositório no GitHub (por exemplo, `$slug`).
        2. Envie todos os arquivos desta pasta para o repositório, na branch `main`.
        3. O GitHub Actions vai compilar o APK automaticamente (workflow `build-apk.yml`).
        4. Baixe o APK em Actions → Build APK → Artifacts.
        5. Instale o APK no celular.

        """.trimIndent() + "\n"

    private fun rootBuildGradle(): String = """
        plugins {
            id("com.android.application") version "8.7.2" apply false
            id("org.jetbrains.kotlin.android") version "2.0.21" apply false
            id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
        }
        """.trimIndent() + "\n"

    private fun settingsGradle(appName: String): String = """
        pluginManagement {
            repositories {
                google()
                mavenCentral()
                gradlePluginPortal()
            }
        }

        dependencyResolutionManagement {
            repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
            repositories {
                google()
                mavenCentral()
            }
        }

        rootProject.name = "$appName"
        include(":app")
        """.trimIndent() + "\n"

    private fun wrapperProperties(): String =
        "distributionBase=GRADLE_USER_HOME\ndistributionPath=wrapper/dists\ndistributionUrl=https\\://services.gradle.org/distributions/gradle-8.9-bin.zip\nnetworkTimeout=10000\nvalidateDistributionUrl=true\nzipStoreBase=GRADLE_USER_HOME\nzipStorePath=wrapper/dists\n"

    private fun workflow(slug: String): String = """
        name: Build APK

        on:
          push:
            branches: [ "main", "master" ]
          workflow_dispatch:

        jobs:
          build:
            runs-on: ubuntu-latest
            steps:
              - name: Checkout repository
                uses: actions/checkout@v4
              - name: Set up JDK 17
                uses: actions/setup-java@v4
                with:
                  java-version: '17'
                  distribution: 'temurin'
              - name: Setup Gradle 8.9
                uses: gradle/actions/setup-gradle@v4
                with:
                  gradle-version: '8.9'
              - name: Build Debug APK
                run: gradle assembleDebug --stacktrace
              - name: Upload Debug APK
                uses: actions/upload-artifact@v4
                with:
                  name: $slug-debug-apk
                  path: app/build/outputs/apk/debug/*.apk
                  retention-days: 30
        """.trimIndent() + "\n"

    private fun appBuildGradle(packageName: String): String = """
        plugins {
            id("com.android.application")
            id("org.jetbrains.kotlin.android")
            id("org.jetbrains.kotlin.plugin.compose")
        }

        android {
            namespace = "$packageName"
            compileSdk = 34

            defaultConfig {
                applicationId = "$packageName"
                minSdk = 24
                targetSdk = 34
                versionCode = 1
                versionName = "1.0.0"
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
            }

            buildFeatures {
                compose = true
            }
        }

        dependencies {
            implementation("androidx.core:core-ktx:1.13.1")
            implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
            implementation("androidx.activity:activity-compose:1.9.3")
            implementation(platform("androidx.compose:compose-bom:2024.10.00"))
            implementation("androidx.compose.ui:ui")
            implementation("androidx.compose.ui:ui-graphics")
            implementation("androidx.compose.ui:ui-tooling-preview")
            implementation("androidx.compose.material3:material3")
        }
        """.trimIndent() + "\n"

    private fun manifest(packageName: String, appName: String): String = """
        <?xml version="1.0" encoding="utf-8"?>
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">

            <uses-permission android:name="android.permission.INTERNET" />

            <application
                android:allowBackup="true"
                android:label="@string/app_name"
                android:supportsRtl="true"
                android:theme="@style/Theme.App">
                <activity
                    android:name=".MainActivity"
                    android:exported="true"
                    android:theme="@style/Theme.App">
                    <intent-filter>
                        <action android:name="android.intent.action.MAIN" />
                        <category android:name="android.intent.category.LAUNCHER" />
                    </intent-filter>
                </activity>
            </application>

        </manifest>
        """.trimIndent() + "\n"

    private fun mainActivity(packageName: String, appName: String, description: String): String {
        val safeDescription = description.replace("\"", "'").replace("\n", " ")
        return """
        package $packageName

        import android.os.Bundle
        import androidx.activity.ComponentActivity
        import androidx.activity.compose.setContent
        import androidx.compose.foundation.layout.Box
        import androidx.compose.foundation.layout.fillMaxSize
        import androidx.compose.foundation.layout.padding
        import androidx.compose.material3.MaterialTheme
        import androidx.compose.material3.Surface
        import androidx.compose.material3.Text
        import androidx.compose.ui.Alignment
        import androidx.compose.ui.Modifier
        import androidx.compose.ui.unit.dp

        class MainActivity : ComponentActivity() {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContent {
                    MaterialTheme {
                        Surface(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$appName — $safeDescription")
                            }
                        }
                    }
                }
            }
        }
        """.trimIndent() + "\n"
    }
}
