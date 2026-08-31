plugins {
    id("pdmonitor.android-library")
}

android {
    namespace = "com.pdmonitor.sensing"
}

// Capture only: audio, IMU, touch, camera. Sampling integrity and the quality gates (C-24, C-25)
// land here in slices 5 and 6. No feature extraction and no vendored library -- extraction is
// reached through features/api.
dependencies {
    implementation(project(":core"))
    implementation(project(":features:api"))
}
