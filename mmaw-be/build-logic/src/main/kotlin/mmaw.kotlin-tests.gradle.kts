// Kotest on JUnit Platform, for modules that have tests.
plugins {
    id("mmaw.kotlin-module")
}

private val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    testImplementation(libs.findLibrary("kotest-runner-junit5").get())
    testImplementation(libs.findLibrary("kotest-assertions-core").get())
}

tasks.test {
    useJUnitPlatform()
}
