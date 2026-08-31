// DEP-1. Every module's compilation depends on the repo-wide boundary scan, so a vendor header
// in application code fails the build rather than appearing in a report nobody reads.
val boundaryCheck = rootProject.tasks.named("checkVendorBoundary")

tasks.configureEach {
    if (name == "preBuild" || name == "check" || name.startsWith("compile")) {
        dependsOn(boundaryCheck)
    }
}
