package com.pdmonitor.features.api

import java.util.ServiceLoader

/** A capability the build does not contain was asked for. */
class CapabilityAbsentException(val capability: Capability) : IllegalStateException(
    "Capability $capability is not present in this build. Under CFG-1 a runtime setting can " +
        "never enable a capability the build profile excluded, so callers check presence and " +
        "render nothing at all -- not a disabled surface."
)

/**
 * What this build can actually extract.
 *
 * Adapters are discovered through [ServiceLoader], so application code never names one. A build
 * profile that excludes a library excludes its adapter, the registry reports the capability
 * absent, and there is nothing to render (CFG-1, DEP-2).
 *
 * The registry is the runtime authority on what is present. The tier-B profile's declaration is
 * checked against it at startup; a disagreement means the build is not what it says it is.
 */
class FeatureExtractorRegistry private constructor(
    private val providers: List<FeatureExtractorProvider>,
    /** Every feature this build can produce, and the extractor that produces it. */
    val declaredFeatures: Map<FeatureId, ExtractorDescriptor>,
) {

    val capabilities: Set<Capability> =
        providers.mapTo(LinkedHashSet()) { it.descriptor.capability }

    fun isPresent(capability: Capability): Boolean = capability in capabilities

    fun providersFor(capability: Capability): List<FeatureExtractorProvider> =
        providers.filter { it.descriptor.capability == capability }

    fun requirePresent(capability: Capability): List<FeatureExtractorProvider> {
        if (!isPresent(capability)) throw CapabilityAbsentException(capability)
        return providersFor(capability)
    }

    companion object {
        fun load(classLoader: ClassLoader = FeatureExtractorRegistry::class.java.classLoader):
            FeatureExtractorRegistry =
            of(ServiceLoader.load(FeatureExtractorProvider::class.java, classLoader).toList())

        fun of(providers: List<FeatureExtractorProvider>): FeatureExtractorRegistry {
            val owners = HashMap<FeatureId, ExtractorDescriptor>()
            providers.forEach { provider ->
                provider.descriptor.features.forEach { id ->
                    val existing = owners.put(id, provider.descriptor)
                    if (existing != null) {
                        throw FeatureIntegrityException(
                            "Feature '$id' is claimed by both ${existing.tool} and " +
                                "${provider.descriptor.tool}. Exactly one tool computes a " +
                                "feature (8.4.2a)."
                        )
                    }
                }
            }
            return FeatureExtractorRegistry(providers.toList(), owners.toMap())
        }
    }
}
