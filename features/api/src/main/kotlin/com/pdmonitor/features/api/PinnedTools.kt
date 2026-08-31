package com.pdmonitor.features.api

/**
 * The pinned tool for each feature (8.4.2a).
 *
 * Exactly one tool computes a given feature. No feature is computed by two tools and merged, and
 * a tool is never swapped to fix a build: openSMILE's HNR and Praat's HNR are different numbers,
 * so a tool change moves the trend independently of the patient.
 *
 * The mapping is a build-level fact, not a setting (21.10). It is supplied by the build profile,
 * so it is recoverable from the artifact that produced a stored value.
 *
 * There is no default. An empty table means no pin has been declared, and every stamp fails --
 * which is the correct behaviour, because a feature with no declared pin has no defensible
 * provenance.
 */
fun interface PinnedToolTable {

    /** The tool name pinned to [id], or null if none has been declared. */
    fun pinnedToolFor(id: FeatureId): String?

    companion object {
        /** No pins declared. Every stamp fails loudly. */
        val EMPTY: PinnedToolTable = PinnedToolTable { null }

        fun of(pins: Map<FeatureId, String>): PinnedToolTable {
            pins.forEach { (id, tool) ->
                require(tool.isNotBlank()) { "Feature ${id.value} is pinned to a blank tool name" }
            }
            val copy = pins.toMap()
            return PinnedToolTable { copy[it] }
        }
    }
}

/** A derived value could not be produced with defensible provenance. Never recoverable at runtime. */
class FeatureIntegrityException(message: String) : IllegalStateException(message)

/**
 * Turns raw extractor output into stamped values, and is the only place [DerivedFeature] is
 * created.
 *
 * Stamping is done here rather than in each extractor so that an extractor cannot forget a stamp,
 * claim a bundle version it is not running under, or emit a feature it did not declare.
 */
class FeatureStamper(private val pinnedTools: PinnedToolTable) {

    fun stamp(
        descriptor: ExtractorDescriptor,
        context: ExtractionContext,
        extracted: ExtractionResult.Extracted,
    ): List<DerivedFeature> {
        val provenance = FeatureProvenance(
            algorithmVersion = descriptor.algorithmVersion,
            configBundleVersion = context.configBundleVersion,
            tool = descriptor.tool,
        )
        return extracted.values.map { value ->
            if (value.id !in descriptor.features) {
                throw FeatureIntegrityException(
                    "${descriptor.tool} emitted '${value.id}', which it does not declare. " +
                        "An undeclared feature cannot be checked against its pinned tool."
                )
            }
            val pinned = pinnedTools.pinnedToolFor(value.id)
                ?: throw FeatureIntegrityException(
                    "No tool is pinned to feature '${value.id}'. One tool per feature is a " +
                        "build-level fact (8.4.2a, 21.10); declare it in the build profile " +
                        "rather than accepting whichever extractor ran."
                )
            if (pinned != descriptor.tool.name) {
                throw FeatureIntegrityException(
                    "Feature '${value.id}' is pinned to '$pinned' but was computed by " +
                        "'${descriptor.tool.name}'. Tools disagree on nominally identical " +
                        "measures (8.4.2a); mixing them corrupts the trend."
                )
            }
            DerivedFeature(
                id = value.id,
                value = value.value,
                unit = value.unit,
                provenance = provenance,
            )
        }
    }
}
