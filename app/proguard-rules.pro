# Adapters are discovered with ServiceLoader, so their provider classes have no compile-time
# references and R8 would otherwise remove them.
-keep class * implements com.pdmonitor.features.api.FeatureExtractorProvider { *; }
-keepnames class com.pdmonitor.features.api.** { *; }
