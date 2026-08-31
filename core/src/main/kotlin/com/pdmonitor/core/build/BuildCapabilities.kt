package com.pdmonitor.core.build

import com.pdmonitor.features.api.Capability
import com.pdmonitor.features.api.FeatureExtractorRegistry

/**
 * What the tier-B build profile says this artifact contains (docs/21-configuration.md 21.2).
 *
 * [profileId] is B-01 and [profileSha256] identifies the exact resolved bundle the artifact was
 * built from, so the configuration behind a stored value stays recoverable (13.2.1).
 */
data class BuildCapabilityDeclaration(
    val profileId: String,
    val profileSha256: String,
    val present: Set<Capability>,
)

/** The build is not what it declares itself to be. Not recoverable at runtime. */
class BuildIntegrityException(message: String) : IllegalStateException(message)

/**
 * Checks the build profile's declaration against what is actually on the classpath.
 *
 * CFG-1 only holds if the two agree. If the profile says a capability is absent and an adapter
 * for it is nevertheless present, a runtime path exists into code the profile excluded; if the
 * profile says present and nothing is there, the app will offer surfaces that cannot work. Both
 * are build faults, so this fails at startup rather than degrading.
 *
 * Only capabilities backed by a B-parameter are checked. VAD, IMU and TOUCH have no tier-B
 * switch -- they are not separately compiled out by any profile in 13.2.4 -- so their presence is
 * decided by the module graph alone and there is nothing to disagree with.
 */
object CapabilityConsistency {

    /** Capability to the tier-B parameter that decides whether it is in the artifact. */
    val PROFILE_BACKED: Map<Capability, String> = linkedMapOf(
        Capability.ACOUSTIC to "B-02",
        Capability.FACIAL to "B-04",
        Capability.ASR to "B-05",
    )

    fun verify(
        declaration: BuildCapabilityDeclaration,
        registry: FeatureExtractorRegistry,
    ) {
        val problems = PROFILE_BACKED.mapNotNull { (capability, parameter) ->
            val declared = capability in declaration.present
            val actual = registry.isPresent(capability)
            when {
                declared == actual -> null
                declared -> "$parameter declares $capability present, but no adapter for it is " +
                    "on the classpath."

                else -> "$parameter declares $capability absent, but an adapter for it is on " +
                    "the classpath. A build must not contain code the profile excluded (DEP-2)."
            }
        }
        if (problems.isNotEmpty()) {
            throw BuildIntegrityException(
                problems.joinToString(
                    separator = "\n  - ",
                    prefix = "Build profile '${declaration.profileId}' " +
                        "(${declaration.profileSha256}) does not match this artifact:\n  - ",
                )
            )
        }
    }
}
