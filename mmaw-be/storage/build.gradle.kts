plugins {
    id("mmaw.kotlin-module")
}

// PostgreSQL adapter: connection pool, migrations, repositories implementing ports from core.
dependencies {
    implementation(projects.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.hikari)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.postgresql)
    runtimeOnly(libs.postgresql)

    testImplementation(libs.testcontainers.postgresql)
}
