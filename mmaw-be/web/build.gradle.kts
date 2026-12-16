plugins {
    id("mmaw.kotlin-module")
}

// Entry adapters (REST, MCP): parse, call a service from core, respond with protocol types.
dependencies {
    api(libs.ktor.server.core)
    implementation(projects.core)
    implementation(projects.protocol)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.serialization.json)

    testImplementation(libs.ktor.server.test.host)
}
