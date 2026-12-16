plugins {
    id("mmaw.kotlin-module")
}

// Adapters to third-party services, implementing ports from core.
dependencies {
    implementation(projects.core)
}
