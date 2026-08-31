package com.pdmonitor.features.api

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val TOOL = ToolIdentity("opensmile", "v3.0.2")
private val OTHER_TOOL = ToolIdentity("praat", "6.4.14")
private val ALGO = AlgorithmVersion("1.0.0")
private val BUNDLE = ConfigBundleVersion("bundle-2026-08-01")

// Placeholder ids. Real feature definitions come from docs/08-biomarkers.md and are declared by
// the extractor that computes them; nothing here is a feature definition.
private val FEATURE_A = FeatureId("test.feature.a")
private val FEATURE_B = FeatureId("test.feature.b")

private fun descriptor(
    capability: Capability = Capability.ACOUSTIC,
    tool: ToolIdentity = TOOL,
    features: Set<FeatureId> = setOf(FEATURE_A),
) = ExtractorDescriptor(capability, tool, ALGO, features)

private class FakeProvider(override val descriptor: ExtractorDescriptor) : FeatureExtractorProvider {
    override fun create(): FeatureExtractor<*> = throw UnsupportedOperationException()
}

class IdentityTest {

    @Test
    fun `tool identity requires a version`() {
        assertFailsWith<IllegalArgumentException> { ToolIdentity("opensmile", "  ") }
    }

    @Test
    fun `tool identity requires a name`() {
        assertFailsWith<IllegalArgumentException> { ToolIdentity("", "v3.0.2") }
    }

    @Test
    fun `algorithm and bundle versions cannot be blank`() {
        assertFailsWith<IllegalArgumentException> { AlgorithmVersion("") }
        assertFailsWith<IllegalArgumentException> { ConfigBundleVersion("") }
    }

    @Test
    fun `feature id cannot be blank`() {
        assertFailsWith<IllegalArgumentException> { FeatureId(" ") }
    }
}

class FeatureValueTest {

    @Test
    fun `a value without a unit is rejected`() {
        assertFailsWith<IllegalArgumentException> { FeatureValue(FEATURE_A, 1.0, "") }
    }

    @Test
    fun `an extractor cannot emit the same feature twice`() {
        assertFailsWith<IllegalArgumentException> {
            ExtractionResult.Extracted(
                listOf(
                    FeatureValue(FEATURE_A, 1.0, "Hz"),
                    FeatureValue(FEATURE_A, 2.0, "Hz"),
                )
            )
        }
    }

    @Test
    fun `an extractor must declare at least one feature`() {
        assertFailsWith<IllegalArgumentException> {
            ExtractorDescriptor(Capability.ACOUSTIC, TOOL, ALGO, emptySet())
        }
    }

    @Test
    fun `a suppressed result must say why`() {
        assertFailsWith<IllegalArgumentException> { ExtractionResult.Suppressed("", "A-27") }
    }
}

class FeatureStamperTest {

    private val pins = PinnedToolTable.of(mapOf(FEATURE_A to TOOL.name))
    private val stamper = FeatureStamper(pins)

    @Test
    fun `a stamped value carries all three stamps`() {
        val stamped = stamper.stamp(
            descriptor(),
            ExtractionContext(BUNDLE),
            ExtractionResult.Extracted(listOf(FeatureValue(FEATURE_A, 42.0, "Hz"))),
        )
        assertEquals(1, stamped.size)
        val provenance = stamped.single().provenance
        assertEquals(ALGO, provenance.algorithmVersion)
        assertEquals(BUNDLE, provenance.configBundleVersion)
        assertEquals(TOOL, provenance.tool)
    }

    @Test
    fun `a feature with no pinned tool fails loudly`() {
        val error = assertFailsWith<FeatureIntegrityException> {
            FeatureStamper(PinnedToolTable.EMPTY).stamp(
                descriptor(),
                ExtractionContext(BUNDLE),
                ExtractionResult.Extracted(listOf(FeatureValue(FEATURE_A, 42.0, "Hz"))),
            )
        }
        assertContains(error.message.orEmpty(), "No tool is pinned")
    }

    @Test
    fun `a feature computed by a tool other than its pinned one is rejected`() {
        val error = assertFailsWith<FeatureIntegrityException> {
            stamper.stamp(
                descriptor(tool = OTHER_TOOL),
                ExtractionContext(BUNDLE),
                ExtractionResult.Extracted(listOf(FeatureValue(FEATURE_A, 42.0, "Hz"))),
            )
        }
        assertContains(error.message.orEmpty(), "pinned to 'opensmile'")
    }

    @Test
    fun `an extractor cannot stamp a feature it did not declare`() {
        val error = assertFailsWith<FeatureIntegrityException> {
            stamper.stamp(
                descriptor(features = setOf(FEATURE_A)),
                ExtractionContext(BUNDLE),
                ExtractionResult.Extracted(listOf(FeatureValue(FEATURE_B, 42.0, "Hz"))),
            )
        }
        assertContains(error.message.orEmpty(), "does not declare")
    }
}

class FeatureExtractorRegistryTest {

    @Test
    fun `an empty build reports no capabilities`() {
        val registry = FeatureExtractorRegistry.of(emptyList())
        assertTrue(registry.capabilities.isEmpty())
        Capability.entries.forEach { assertFalse(registry.isPresent(it)) }
    }

    @Test
    fun `asking for an absent capability throws rather than returning empty`() {
        val registry = FeatureExtractorRegistry.of(emptyList())
        val error = assertFailsWith<CapabilityAbsentException> {
            registry.requirePresent(Capability.ASR)
        }
        assertEquals(Capability.ASR, error.capability)
    }

    @Test
    fun `two extractors cannot claim the same feature`() {
        val error = assertFailsWith<FeatureIntegrityException> {
            FeatureExtractorRegistry.of(
                listOf(
                    FakeProvider(descriptor(tool = TOOL)),
                    FakeProvider(descriptor(tool = OTHER_TOOL)),
                )
            )
        }
        assertContains(error.message.orEmpty(), "claimed by both")
    }

    @Test
    fun `distinct extractors coexist and are addressable by capability`() {
        val acoustic = descriptor(Capability.ACOUSTIC, TOOL, setOf(FEATURE_A))
        val touch = descriptor(
            Capability.TOUCH,
            ToolIdentity(ToolIdentity.IN_HOUSE, "1.0.0"),
            setOf(FEATURE_B),
        )
        val registry = FeatureExtractorRegistry.of(
            listOf(FakeProvider(acoustic), FakeProvider(touch))
        )
        assertEquals(setOf(Capability.ACOUSTIC, Capability.TOUCH), registry.capabilities)
        assertEquals(listOf(acoustic), registry.providersFor(Capability.ACOUSTIC).map { it.descriptor })
        assertEquals(acoustic, registry.declaredFeatures.getValue(FEATURE_A))
    }
}
