package com.pdmonitor.core.build

import com.pdmonitor.features.api.AlgorithmVersion
import com.pdmonitor.features.api.Capability
import com.pdmonitor.features.api.ExtractorDescriptor
import com.pdmonitor.features.api.FeatureExtractor
import com.pdmonitor.features.api.FeatureExtractorProvider
import com.pdmonitor.features.api.FeatureExtractorRegistry
import com.pdmonitor.features.api.FeatureId
import com.pdmonitor.features.api.ToolIdentity
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

private fun provider(capability: Capability, feature: String) = object : FeatureExtractorProvider {
    override val descriptor = ExtractorDescriptor(
        capability = capability,
        tool = ToolIdentity("test-tool", "0.0.0"),
        algorithmVersion = AlgorithmVersion("0.0.0"),
        features = setOf(FeatureId(feature)),
    )

    override fun create(): FeatureExtractor<*> = throw UnsupportedOperationException()
}

private fun declaration(vararg present: Capability) = BuildCapabilityDeclaration(
    profileId = "standard",
    profileSha256 = "0".repeat(64),
    present = present.toSet(),
)

class CapabilityConsistencyTest {

    @Test
    fun `an empty build with an empty declaration is consistent`() {
        CapabilityConsistency.verify(declaration(), FeatureExtractorRegistry.of(emptyList()))
    }

    @Test
    fun `a declared capability with no adapter fails the build`() {
        val error = assertFailsWith<BuildIntegrityException> {
            CapabilityConsistency.verify(
                declaration(Capability.ACOUSTIC),
                FeatureExtractorRegistry.of(emptyList()),
            )
        }
        assertContains(error.message.orEmpty(), "B-02 declares ACOUSTIC present")
    }

    @Test
    fun `an adapter the profile excluded fails the build`() {
        val error = assertFailsWith<BuildIntegrityException> {
            CapabilityConsistency.verify(
                declaration(),
                FeatureExtractorRegistry.of(listOf(provider(Capability.FACIAL, "x"))),
            )
        }
        assertContains(error.message.orEmpty(), "DEP-2")
    }

    @Test
    fun `capabilities with no tier-B switch are not checked`() {
        // TOUCH has no B-parameter, so its presence is decided by the module graph alone.
        CapabilityConsistency.verify(
            declaration(),
            FeatureExtractorRegistry.of(listOf(provider(Capability.TOUCH, "y"))),
        )
    }

    @Test
    fun `a matching declaration passes`() {
        CapabilityConsistency.verify(
            declaration(Capability.ACOUSTIC),
            FeatureExtractorRegistry.of(listOf(provider(Capability.ACOUSTIC, "z"))),
        )
    }
}
