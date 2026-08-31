import com.pdmonitor.build.VendorBoundaryCheck

// Repo-wide verification, applied to the root project only.
//
// The task lives here rather than in the root build script because the root script has no
// classpath entry for build-logic's classes unless it applies one of its plugins.

val checkVendorBoundary = tasks.register<VendorBoundaryCheck>("checkVendorBoundary") {
    repoRoot.set(layout.projectDirectory)
    rules.set(layout.projectDirectory.file("tools/vendor-boundary/boundary-rules.json"))
    report.set(layout.buildDirectory.file("reports/vendor-boundary/report.json"))
}

tasks.register("check") {
    group = "verification"
    description = "Repo-wide checks that do not belong to a single module."
    dependsOn(checkVendorBoundary)
}
