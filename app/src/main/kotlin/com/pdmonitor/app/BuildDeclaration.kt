package com.pdmonitor.app

import com.pdmonitor.core.build.BuildCapabilityDeclaration
import com.pdmonitor.features.api.Capability

/**
 * The tier-B declaration, read from the values the build profile baked into this artifact.
 *
 * These are compile-time constants. There is deliberately no path that lets a runtime setting
 * change one (CFG-1, DEP-2).
 */
object BuildDeclaration {

    fun read(): BuildCapabilityDeclaration = BuildCapabilityDeclaration(
        profileId = BuildConfig.PROFILE_ID,
        profileSha256 = BuildConfig.PROFILE_SHA256,
        present = buildSet {
            if (BuildConfig.CAPABILITY_ACOUSTIC) add(Capability.ACOUSTIC)
            if (BuildConfig.CAPABILITY_FACIAL_AU) add(Capability.FACIAL)
            if (BuildConfig.CAPABILITY_ASR_ON_DEVICE) add(Capability.ASR)
        },
    )
}
