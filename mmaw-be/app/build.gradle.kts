plugins {
    id("mmaw.kotlin-module")
    alias(libs.plugins.ktor)
}

// Composition root: the only module that sees all the others, and the only one that knows Koin.
dependencies {
    implementation(projects.core)
    implementation(projects.external)
    implementation(projects.storage)
    implementation(projects.web)
    implementation(libs.ktor.server.netty)
    implementation(libs.koin.ktor)
    runtimeOnly(libs.logback.classic)
}

application {
    mainClass = "mmaw.app.MainKt"
}

tasks.shadowJar {
    // Flyway finds its PostgreSQL support through service files that several jars share.
    mergeServiceFiles()
}
