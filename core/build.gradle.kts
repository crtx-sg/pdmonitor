plugins {
    id("pdmonitor.jvm-library")
}

// core is domain logic: no third-party DSP, no vendor headers, and no Android. Keeping it a
// plain JVM module makes that structural rather than a convention, and keeps it testable
// against synthetic inputs without a device (15).
dependencies {
    api(project(":features:api"))

    testImplementation(libs.kotlin.test)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
