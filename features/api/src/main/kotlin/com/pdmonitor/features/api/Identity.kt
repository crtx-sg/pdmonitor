package com.pdmonitor.features.api

/**
 * Identity of a feature.
 *
 * Feature definitions live in docs/08-biomarkers.md. This type deliberately carries no catalogue:
 * an id is declared by the extractor that computes it, and a feature that is not in the
 * specification does not get invented here.
 */
@JvmInline
value class FeatureId(val value: String) {
    init {
        require(value.isNotBlank()) { "FeatureId must not be blank" }
    }

    override fun toString(): String = value
}

/**
 * The library that computed a value, and its exact version.
 *
 * Required on every derived value (DEP-5). Tools disagree on nominally identical measures --
 * openSMILE's HNR in dB does not match Praat's (8.4.2a) -- so a value whose producing library is
 * unknown cannot be placed on a trend.
 *
 * [name] identifies the library, or the string `in-house` for a feature this product computes
 * itself. [version] is the pinned upstream tag or commit, matching external/<library>/VERSION.
 */
data class ToolIdentity(val name: String, val version: String) {
    init {
        require(name.isNotBlank()) { "ToolIdentity.name must not be blank (DEP-5)" }
        require(version.isNotBlank()) { "ToolIdentity.version must not be blank (DEP-5)" }
    }

    override fun toString(): String = "$name@$version"

    companion object {
        const val IN_HOUSE: String = "in-house"
    }
}

/** Version of the extraction algorithm itself, independent of the library it runs on. */
@JvmInline
value class AlgorithmVersion(val value: String) {
    init {
        require(value.isNotBlank()) { "AlgorithmVersion must not be blank (DEP-5)" }
    }

    override fun toString(): String = value
}

/**
 * Version of the tier-A algorithm configuration bundle in force when a value was computed
 * (CFG-2). A threshold that changes retroactively changes what a historical trend means; without
 * this stamp that change is invisible.
 */
@JvmInline
value class ConfigBundleVersion(val value: String) {
    init {
        require(value.isNotBlank()) { "ConfigBundleVersion must not be blank (CFG-2)" }
    }

    override fun toString(): String = value
}
