plugins {
    id("mmaw.kotlin-module")
    alias(libs.plugins.kotlin.serialization)
}

// Wire contracts shared by REST and MCP. No logic and no dependency on core:
// web maps between the two, so the wire format can change independently.
dependencies {
    api(libs.serialization.json)
}
