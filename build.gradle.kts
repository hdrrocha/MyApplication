// Top-level build file. Plugins externos (versionados) ficam no classpath via apply false.
// Os plugins embutidos no AGP 9 (kotlin.multiplatform, android.kotlin.multiplatform.library)
// são aplicados sem versão direto nos módulos, então NÃO entram aqui.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}
