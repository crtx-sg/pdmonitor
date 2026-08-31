plugins {
    id("pdmonitor.android-application")
}

android {
    namespace = "com.pdmonitor.app"

    defaultConfig {
        applicationId = "com.pdmonitor.app"
        versionCode = 1
        versionName = "0.1.0-slice0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":features:api"))
    implementation(project(":sensing"))

    // Adapters are never compile dependencies. Per build profile they go on the runtime classpath
    // only, and are discovered through FeatureExtractorRegistry, so application code cannot name
    // one (DEP-1, MOD-1). There are none yet: no library has cleared the 13.2.2 licence
    // determination.

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
}
