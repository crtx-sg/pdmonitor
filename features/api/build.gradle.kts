plugins {
    id("pdmonitor.jvm-library")
}

// features/api has no dependencies, and that is the point. It is the only surface application
// code uses to reach any extractor (13.1.1), so anything it depends on becomes something the
// whole application depends on.
dependencies {
    testImplementation(libs.kotlin.test)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}
