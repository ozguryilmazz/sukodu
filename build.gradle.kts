// AGP 9 Kotlin desteğini kendi içinde getirir (Kotlin 2.2.10); Compose
// derleyici eklentisinin sürümü bu Kotlin sürümüyle aynı olmalıdır.
plugins {
    id("com.android.application") version "9.0.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
