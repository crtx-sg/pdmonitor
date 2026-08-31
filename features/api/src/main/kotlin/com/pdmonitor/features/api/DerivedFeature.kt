package com.pdmonitor.features.api

/**
 * The three stamps every derived value carries (DEP-5, CFG-2).
 *
 * A row without all three is a bug, so this type has no way to represent a partial stamp: every
 * component is non-null and validated non-blank at construction.
 */
data class FeatureProvenance(
    val algorithmVersion: AlgorithmVersion,
    val configBundleVersion: ConfigBundleVersion,
    val tool: ToolIdentity,
)

/** A value an extractor produced, before it is stamped. Never persisted in this form. */
data class FeatureValue(
    val id: FeatureId,
    val value: Double,
    val unit: String,
) {
    init {
        require(unit.isNotBlank()) {
            "FeatureValue ${id.value} has no unit. 8.2 requires units to be specified per feature."
        }
    }
}

/**
 * A stamped value, the only form that may be persisted.
 *
 * Construct these through [FeatureStamper], not directly: the stamper is where the declared
 * feature set and the pinned-tool mapping are checked.
 */
data class DerivedFeature(
    val id: FeatureId,
    val value: Double,
    val unit: String,
    val provenance: FeatureProvenance,
)
