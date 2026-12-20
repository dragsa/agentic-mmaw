plugins {
    id("mmaw.kotlin-tests")
}

dependencies {
    // `api`: `dataModule` returns a Koin module.
    api(libs.koin.core)
    implementation(project(":core"))
    implementation(libs.coroutines.core)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.flyway.core)
    implementation(libs.hikari)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.testcontainers.postgresql)
}
