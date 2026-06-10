// App Desktop (JVM) com Compose Multiplatform. Módulo KMP com um único target jvm para
// reaproveitar o plugin kotlin.multiplatform sem versão (proven no spike). Fase 1: roda
// local-only (Room sem sync) — sem Firebase.
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvm()

    sourceSets {
        jvmMain.dependencies {
            implementation(project(":shared"))
            implementation(compose.desktop.currentOs)
            implementation(libs.koin.core)
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.example.myapplication.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "KmpTaskListCloud"
            packageVersion = "1.0.0"
        }
    }
}
