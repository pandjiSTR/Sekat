plugins {
    id("com.android.application") version "9.2.1" apply false
    // Pin KGP for AGP's built-in Kotlin without applying kotlin-android in :app.
    id("org.jetbrains.kotlin.android") version "2.4.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("com.google.devtools.ksp") version "2.3.15" apply false
}
