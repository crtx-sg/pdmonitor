plugins {
    id("pdmonitor.root")

    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// docs/13-architecture.md 13.2.3 puts source-controlled build profiles and NDK toolchains in
// /build, which is also Gradle's default output directory for the root project. The root
// project's output is moved aside; subprojects keep the conventional <module>/build.
layout.buildDirectory.set(layout.projectDirectory.dir(".gradle-out"))
