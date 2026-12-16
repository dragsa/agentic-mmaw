plugins {
    id("mmaw.kotlin-module")
}

// Domain, application services, ports. No frameworks, no infrastructure.
dependencies {
    api(libs.arrow.core)
}
