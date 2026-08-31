plugins {
    `kotlin-dsl`
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
}

dependencies {
    // Present so the precompiled script plugins below can apply these plugins by id.
    implementation(localGroovy()) // groovy.json.JsonSlurper, for build/profiles/*.json
    implementation(libs.agp.gradle.plugin)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.compose.compiler.gradle.plugin)
}
