plugins {
    id("mmaw.kotlin-tests")
    alias(libs.plugins.ktor)
}

application {
    mainClass = "mmaw.app.MainKt"
}

dependencies {
    implementation(project(":common"))
    implementation(project(":core"))
    implementation(project(":data"))
    implementation(project(":http"))
    implementation(project(":mcp"))
    implementation(project(":protocol"))
    implementation(project(":research"))
    implementation(libs.arrow.core)
    implementation(libs.koin.ktor)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    runtimeOnly(libs.logback.classic)

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.testcontainers.postgresql)
}
