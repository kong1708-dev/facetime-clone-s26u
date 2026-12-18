// Top-level build file (AGP 9.x uses built-in Kotlin — do NOT apply org.jetbrains.kotlin.android)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
