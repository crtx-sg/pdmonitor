package com.pdmonitor.build

import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.provider.ProviderFactory
import org.gradle.process.ExecOperations

/**
 * DEP-1 and the module-boundary rules, enforced as a build failure.
 *
 * The scan itself lives in `tools/vendor-boundary/vendor_boundary.py` rather than in this task,
 * for two reasons. It has to read C/C++ sources and CMake files, which Android Lint does not
 * look at, so a lint detector could only ever cover half of DEP-1. And CI has to be able to run
 * the same check without configuring an Android SDK.
 *
 * Deliberately never up to date: the check is under a second, and a stale pass on a rule that
 * exists to stop a vendor header reaching application code is not a trade worth making.
 */
abstract class VendorBoundaryCheck @Inject constructor(
    private val execOperations: ExecOperations,
    private val providerFactory: ProviderFactory,
) : DefaultTask() {

    @get:Internal
    abstract val repoRoot: DirectoryProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val rules: RegularFileProperty

    @get:OutputFile
    abstract val report: RegularFileProperty

    init {
        group = "verification"
        description = "Fails the build if application code reaches a vendored library (DEP-1)."
        outputs.upToDateWhen { false }
    }

    @TaskAction
    fun run() {
        val root = repoRoot.get().asFile
        val script = root.resolve("tools/vendor-boundary/vendor_boundary.py")
        if (!script.isFile) {
            throw org.gradle.api.GradleException("Boundary checker missing: $script")
        }
        val reportFile = report.get().asFile
        reportFile.parentFile.mkdirs()

        val result = execOperations.exec {
            commandLine(
                pythonExecutable(),
                script.absolutePath,
                "--root", root.absolutePath,
                "--rules", rules.get().asFile.absolutePath,
                "--json", reportFile.absolutePath,
            )
            isIgnoreExitValue = true
        }
        if (result.exitValue != 0) {
            throw org.gradle.api.GradleException(
                "Vendor/module boundary violations found. Report: $reportFile"
            )
        }
    }

    private fun pythonExecutable(): String =
        providerFactory.environmentVariable("PDMONITOR_PYTHON").orNull
            ?: if (System.getProperty("os.name").startsWith("Windows")) "python" else "python3"
}
