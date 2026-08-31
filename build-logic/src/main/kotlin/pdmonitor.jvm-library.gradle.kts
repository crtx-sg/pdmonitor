plugins {
    id("org.jetbrains.kotlin.jvm")
    id("pdmonitor.boundary")
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
