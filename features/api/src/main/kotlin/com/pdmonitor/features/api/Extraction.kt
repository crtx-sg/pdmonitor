package com.pdmonitor.features.api

/** Marker for whatever an extractor consumes. Concrete signal types belong to the sensing layer. */
interface ExtractorInput

/**
 * Everything an extraction needs that is not the signal itself.
 *
 * [configBundleVersion] is supplied by the caller rather than the extractor so that an extractor
 * cannot stamp a bundle version it merely believes it is running under.
 */
data class ExtractionContext(
    val configBundleVersion: ConfigBundleVersion,
)

/** What an extractor declares about itself. */
data class ExtractorDescriptor(
    val capability: Capability,
    val tool: ToolIdentity,
    val algorithmVersion: AlgorithmVersion,
    val features: Set<FeatureId>,
) {
    init {
        require(features.isNotEmpty()) {
            "Extractor for $capability declares no features. An extractor that produces " +
                "undeclared values cannot be checked against its pinned tool."
        }
    }
}

/**
 * Outcome of one extraction.
 *
 * [Suppressed] is a first-class outcome, not an error. A quality gate that fails -- ASR
 * confidence below its floor (A-27), a phonation trial shorter than A-29 -- must suppress the
 * affected features and say so, rather than emit silently degraded numbers (8.1).
 */
sealed interface ExtractionResult {

    data class Extracted(val values: List<FeatureValue>) : ExtractionResult {
        init {
            val duplicates = values.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
            require(duplicates.isEmpty()) {
                "Extractor emitted the same feature more than once: $duplicates"
            }
        }
    }

    /** The signal was captured but the features are not trustworthy. [reason] reaches the report. */
    data class Suppressed(val reason: String, val gate: String?) : ExtractionResult {
        init {
            require(reason.isNotBlank()) { "A suppressed extraction must state why" }
        }
    }

    /** Extraction could not run. Distinct from [Suppressed], which is a quality decision. */
    data class Failed(val reason: String, val cause: Throwable? = null) : ExtractionResult {
        init {
            require(reason.isNotBlank()) { "A failed extraction must state why" }
        }
    }
}

/**
 * The single surface application code uses to reach any extractor, vendored or in-house
 * (13.1.1, 13.2.3).
 *
 * Implementations live under features/adapters and are never referenced by application code
 * directly -- they are discovered at runtime through [FeatureExtractorRegistry].
 */
interface FeatureExtractor<in I : ExtractorInput> {
    val descriptor: ExtractorDescriptor

    fun extract(input: I, context: ExtractionContext): ExtractionResult
}

/** Service-loader entry point for one extractor. */
interface FeatureExtractorProvider {
    val descriptor: ExtractorDescriptor

    fun create(): FeatureExtractor<*>
}
