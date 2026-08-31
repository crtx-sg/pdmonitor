pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // No module may declare its own repositories: DEP-4 pinning is only meaningful if every
    // artifact comes from a known set of sources.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "pdmonitor"

// Module boundaries. The dependency matrix that goes with them is enforced by
// tools/vendor-boundary (rules MOD-1..MOD-3), not by convention.
//
//   :app                      shell, UI, navigation           -> :core, :features:api, :sensing
//   :core                     domain logic, pure JVM          -> :features:api
//   :sensing                  audio, IMU, touch, camera       -> :core
//   :features:api             extractor contracts, pure JVM   -> (nothing)
//   :features:adapters:*      one thin adapter per library    -> :features:api, :external:*
//
// There are no adapters yet: no library has cleared the 13.2.2 licence determination.
include(":app")
include(":core")
include(":sensing")
include(":features:api")
