package com.pdmonitor.build

import groovy.json.JsonSlurper
import java.io.File
import java.security.MessageDigest
import org.gradle.api.GradleException

/**
 * Tier-B configuration (docs/21-configuration.md 21.2), resolved from build/profiles/.
 *
 * Three rules this loader exists to enforce:
 *
 *  - Every B-parameter in the register resolves to a value, or the build fails naming the id.
 *    A build profile with a hole in it is a build that measures something undefined.
 *  - A value still marked [VERIFY] or [OPEN] fails the build. It is never defaulted
 *    (CLAUDE.md, invariant 6).
 *  - An override for an id that is not in the register fails the build. If it is not in
 *    docs/21-configuration.md, it is not configurable (CFG rule, 21).
 *
 * A parameter naming a vendored library also carries a state:
 *   "planned"  - named by 13.2.4 for this profile, not yet vendored. Not compiled in; the
 *                capability is absent at runtime and CFG-1 means its surfaces do not render.
 *   "vendored" - external/<library>/ exists with a pinned VERSION. Compiled in.
 */
data class ResolvedProfile(
    val id: String,
    val parameters: Map<String, ProfileParameter>,
    val capabilities: Map<String, Boolean>,
    val json: String,
    val sha256: String,
)

data class ProfileParameter(
    val id: String,
    val name: String,
    val value: String,
    val state: String?,
    val library: String?,
    val pinnedTag: String?,
    val source: String,
)

object BuildProfileLoader {

    private val UNRESOLVED = Regex("""\[(VERIFY|OPEN|CLINICAL REVIEW|REG)""")

    /** Capability id -> the B-parameter that determines whether it is present in the artifact. */
    val CAPABILITY_SOURCES: Map<String, String> = linkedMapOf(
        "ACOUSTIC" to "B-02",
        "SUPPLEMENTARY_DSP" to "B-03",
        "FACIAL_AU" to "B-04",
        "ASR_ON_DEVICE" to "B-05",
        "SERVER_TIER" to "B-06",
        "CAMERA_CAPTURE" to "B-07",
    )

    fun load(profilesDir: File, externalDir: File, profileId: String): ResolvedProfile {
        val defaults = readParameters(profilesDir.resolve("defaults.json"))
        val overrideFile = profilesDir.resolve("$profileId.json")
        if (!overrideFile.isFile) {
            val known = profilesDir.listFiles()
                ?.filter { it.name.endsWith(".json") && it.name != "defaults.json" }
                ?.map { it.name.removeSuffix(".json") }
                ?.sorted()
                .orEmpty()
            throw GradleException(
                "Unknown build profile '$profileId' (B-01). Known profiles: $known"
            )
        }
        val overrides = readParameters(overrideFile)
        gateReason(overrideFile)?.let { reason ->
            throw GradleException(
                "Build profile '$profileId' is gated and cannot be built: $reason"
            )
        }

        overrides.keys.firstOrNull { it !in defaults.keys }?.let {
            throw GradleException(
                "Profile '$profileId' sets '$it', which is not in the tier-B register. " +
                    "If it is not in docs/21-configuration.md 21.2 it is not configurable."
            )
        }

        val merged = LinkedHashMap(defaults)
        overrides.forEach { (id, override) ->
            val base = defaults.getValue(id)
            merged[id] = base.copy(
                value = override.value.ifBlank { base.value },
                state = override.state ?: base.state,
                library = override.library ?: base.library,
                pinnedTag = override.pinnedTag ?: base.pinnedTag,
                source = override.source,
            )
        }
        merged["B-01"] = merged.getValue("B-01").copy(value = profileId)

        validate(profileId, merged, externalDir)

        val capabilities = CAPABILITY_SOURCES.mapValues { (_, paramId) ->
            isPresent(merged.getValue(paramId))
        }
        val json = render(profileId, merged, capabilities)
        return ResolvedProfile(profileId, merged, capabilities, json, sha256(json))
    }

    private fun validate(profileId: String, params: Map<String, ProfileParameter>, externalDir: File) {
        val errors = mutableListOf<String>()
        params.values.forEach { p ->
            when {
                p.value.isBlank() ->
                    errors += "${p.id} (${p.name}) has no value. Set it in build/profiles/, " +
                        "do not default it."

                UNRESOLVED.containsMatchIn(p.value) ->
                    errors += "${p.id} (${p.name}) is unresolved: '${p.value}'. See ${p.source}. " +
                        "A plausible default is worse than a missing one."
            }
            if (p.state != null && p.state !in setOf("planned", "vendored", "absent")) {
                errors += "${p.id} has unknown state '${p.state}'."
            }
            if (p.state == "vendored") {
                val lib = p.library
                when {
                    lib == null ->
                        errors += "${p.id} is vendored but names no library."

                    !externalDir.resolve("$lib/VERSION").isFile ->
                        errors += "${p.id} declares '$lib' vendored, but external/$lib/VERSION " +
                            "does not exist (13.2.3, DEP-4)."
                }
                if (p.pinnedTag.isNullOrBlank()) {
                    errors += "${p.id} declares a vendored library with no pinned tag (DEP-4)."
                }
            }
        }
        if (errors.isNotEmpty()) {
            throw GradleException(
                errors.joinToString(
                    separator = "\n  - ",
                    prefix = "Build profile '$profileId' is not usable:\n  - ",
                )
            )
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun gateReason(file: File): String? {
        val root = JsonSlurper().parseText(file.readText()) as? Map<String, Any?> ?: return null
        val gated = root["gated"] as? Map<String, Any?> ?: return null
        val reason = gated["reason"]?.toString() ?: "no reason recorded"
        val refs = (gated["references"] as? List<*>)?.joinToString(", ").orEmpty()
        return if (refs.isEmpty()) reason else "$reason (see $refs)"
    }

    private fun isPresent(p: ProfileParameter): Boolean = when {
        p.value in setOf("absent", "none", "out", "false") -> false
        p.state == "planned" || p.state == "absent" -> false
        else -> true
    }

    @Suppress("UNCHECKED_CAST")
    private fun readParameters(file: File): LinkedHashMap<String, ProfileParameter> {
        if (!file.isFile) throw GradleException("Missing profile file: $file")
        // parseText over a File read, so Gradle's configuration cache sees the file as an input.
        val root = JsonSlurper().parseText(file.readText()) as? Map<String, Any?>
            ?: throw GradleException("Malformed profile file: $file")
        val params = root["parameters"] as? Map<String, Any?> ?: emptyMap()
        val out = LinkedHashMap<String, ProfileParameter>()
        params.forEach { (id, raw) ->
            val m = raw as? Map<String, Any?>
                ?: throw GradleException("Malformed parameter '$id' in $file")
            out[id] = ProfileParameter(
                id = id,
                name = m["name"]?.toString() ?: id,
                value = m["value"]?.toString() ?: "",
                state = m["state"]?.toString(),
                library = m["library"]?.toString(),
                pinnedTag = m["pinnedTag"]?.toString(),
                source = m["source"]?.toString() ?: file.name,
            )
        }
        return out
    }

    private fun render(
        profileId: String,
        params: Map<String, ProfileParameter>,
        capabilities: Map<String, Boolean>,
    ): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"profile\": \"").append(profileId).append("\",\n")
        sb.append("  \"register\": \"docs/21-configuration.md 21.2\",\n")
        sb.append("  \"parameters\": {\n")
        params.values.forEachIndexed { i, p ->
            sb.append("    \"").append(p.id).append("\": {")
            sb.append("\"name\": \"").append(esc(p.name)).append("\", ")
            sb.append("\"value\": \"").append(esc(p.value)).append("\"")
            p.state?.let { sb.append(", \"state\": \"").append(esc(it)).append("\"") }
            p.library?.let { sb.append(", \"library\": \"").append(esc(it)).append("\"") }
            p.pinnedTag?.let { sb.append(", \"pinnedTag\": \"").append(esc(it)).append("\"") }
            sb.append(", \"source\": \"").append(esc(p.source)).append("\"}")
            sb.append(if (i == params.size - 1) "\n" else ",\n")
        }
        sb.append("  },\n")
        sb.append("  \"capabilities\": {\n")
        capabilities.entries.forEachIndexed { i, (k, v) ->
            sb.append("    \"").append(k).append("\": ").append(v)
            sb.append(if (i == capabilities.size - 1) "\n" else ",\n")
        }
        sb.append("  }\n")
        sb.append("}\n")
        return sb.toString()
    }

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
