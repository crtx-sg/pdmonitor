import com.android.build.gradle.BaseExtension
import com.pdmonitor.build.ResolvedProfile
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

// Android settings shared by :app and every Android library module.
// minSdk (B-09) and ABIs (B-08) come from the resolved build profile, never from this file --
// they are registered tier-B parameters.

apply(plugin = "pdmonitor.profile")
apply(plugin = "pdmonitor.boundary")

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val profile = extensions.extraProperties["pdmonitorProfile"] as ResolvedProfile

val minSdkValue = profile.parameters.getValue("B-09").value.toIntOrNull()
    ?: error("B-09 minimum Android API is not an integer: '${profile.parameters.getValue("B-09").value}'")
val abiList = profile.parameters.getValue("B-08").value
    .split(",").map { it.trim() }.filter { it.isNotEmpty() }
require(abiList.isNotEmpty()) { "B-08 target ABIs is empty for profile '${profile.id}'." }

extensions.configure<BaseExtension>("android") {
    compileSdkVersion(libs.findVersion("compileSdk").get().requiredVersion.toInt())

    defaultConfig {
        minSdk = minSdkValue
        ndk { abiFilters.addAll(abiList) }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

extensions.configure<KotlinAndroidProjectExtension>("kotlin") {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
