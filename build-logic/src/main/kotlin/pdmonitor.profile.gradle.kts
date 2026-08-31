import com.pdmonitor.build.BuildProfileLoader
import com.pdmonitor.build.ResolvedProfile

// Tier-B configuration (docs/21-configuration.md 21.2), resolved once per build.
//
// B-01 is a build input, not a setting: ./gradlew -Ppdmonitor.profile=lean :app:assemble
// Nothing in the profile is reachable from a runtime setting (CFG-1 / DEP-2).
val profileId: String =
    (project.findProperty("pdmonitor.profile") as String?)?.trim().takeUnless { it.isNullOrEmpty() }
        ?: error("B-01 build profile is not set. Set pdmonitor.profile in gradle.properties.")

val resolvedProfile: ResolvedProfile = BuildProfileLoader.load(
    profilesDir = rootProject.layout.projectDirectory.dir("build/profiles").asFile,
    externalDir = rootProject.layout.projectDirectory.dir("external").asFile,
    profileId = profileId,
)

extensions.extraProperties["pdmonitorProfile"] = resolvedProfile

tasks.register("printBuildProfile") {
    group = "help"
    description = "Prints the resolved tier-B configuration for this build."
    val text = resolvedProfile.json
    val sha = resolvedProfile.sha256
    doLast {
        println(text)
        println("sha256=$sha")
    }
}
