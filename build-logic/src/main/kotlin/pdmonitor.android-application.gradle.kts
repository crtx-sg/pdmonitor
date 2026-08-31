import com.android.build.api.dsl.ApplicationExtension
import com.pdmonitor.build.BuildProfileLoader
import com.pdmonitor.build.ResolvedProfile
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // Kotlin 2.x ships the Compose compiler as a separate plugin; buildFeatures.compose alone
    // is not enough.
    id("org.jetbrains.kotlin.plugin.compose")
}

apply(plugin = "pdmonitor.android-common")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val profile = extensions.extraProperties["pdmonitorProfile"] as ResolvedProfile

// The resolved tier-B bundle ships inside the artifact, so the configuration a build was made
// with is recoverable from the artifact itself (13.2.1, DEP-5).
val generatedAssets = layout.buildDirectory.dir("generated/pdmonitor/assets")
val writeProfileAsset = tasks.register("generateBuildProfileAsset") {
    group = "build"
    description = "Writes the resolved tier-B configuration into the artifact's assets."
    val json = profile.json
    val outDir = generatedAssets
    outputs.dir(outDir)
    doLast {
        val f = outDir.get().file("build-profile.json").asFile
        f.parentFile.mkdirs()
        f.writeText(json)
    }
}

extensions.configure<ApplicationExtension>("android") {
    defaultConfig {
        targetSdk = libs.findVersion("targetSdk").get().requiredVersion.toInt()

        buildConfigField("String", "PROFILE_ID", "\"${profile.id}\"")
        buildConfigField("String", "PROFILE_SHA256", "\"${profile.sha256}\"")
        // CFG-1: what the build actually contains. A runtime setting can never flip one of these
        // to true, and a surface for a false capability is not rendered at all.
        BuildProfileLoader.CAPABILITY_SOURCES.keys.forEach { capability ->
            buildConfigField(
                "boolean",
                "CAPABILITY_$capability",
                profile.capabilities.getValue(capability).toString(),
            )
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    sourceSets.getByName("main") {
        assets.srcDir(generatedAssets)
    }
}

tasks.named("preBuild") { dependsOn(writeProfileAsset) }
