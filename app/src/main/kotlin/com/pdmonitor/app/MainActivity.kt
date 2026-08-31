package com.pdmonitor.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pdmonitor.core.build.BuildCapabilityDeclaration
import com.pdmonitor.core.build.CapabilityConsistency
import com.pdmonitor.features.api.FeatureExtractorRegistry

/**
 * Slice 0 shell. It exists to prove the boundaries hold end to end: the app resolves the registry
 * without naming an adapter, and fails fast if the artifact does not match its build profile.
 *
 * The screen renders only capabilities that are actually present. A capability the build excluded
 * has no row at all -- not a row that is greyed out (CFG-1).
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val declaration = BuildDeclaration.read()
        val registry = FeatureExtractorRegistry.load()
        // A mismatch means the artifact is not the build it claims to be. Crashing here is the
        // correct outcome: measuring with an unknown configuration is worse than not measuring.
        CapabilityConsistency.verify(declaration, registry)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BuildStatus(declaration, registry)
                }
            }
        }
    }
}

@Composable
private fun BuildStatus(
    declaration: BuildCapabilityDeclaration,
    registry: FeatureExtractorRegistry,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(text = "PD Monitor", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Text(text = "Build profile (B-01): ${declaration.profileId}")
        Text(text = "Profile bundle: ${declaration.profileSha256.take(12)}")
        Spacer(Modifier.height(16.dp))

        Text(text = "Feature extraction compiled in", style = MaterialTheme.typography.titleMedium)
        if (registry.capabilities.isEmpty()) {
            Text(
                text = "None. No extraction library has cleared its licence determination " +
                    "(13.2.2), so none is vendored yet.",
            )
        } else {
            registry.capabilities.forEach { capability ->
                Text(text = "- $capability")
            }
        }
    }
}
