plugins {
    id("mmaw.kotlin-tests")
}

dependencies {
    implementation(project(":core"))
    implementation(project(":protocol"))
    implementation(libs.ktor.serialization.json)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.core)

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.swagger.request.validator.core)
}
