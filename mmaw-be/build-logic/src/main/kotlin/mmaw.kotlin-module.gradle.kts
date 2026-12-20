// Compilation and static analysis, for every module.
plugins {
    kotlin("jvm")
    id("io.gitlab.arturbosch.detekt")
    id("org.jlleitschuh.gradle.ktlint")
}

private val libs = the<VersionCatalogsExtension>().named("libs")
private val jdk = libs.findVersion("jdk").get().requiredVersion

kotlin {
    jvmToolchain(jdk.toInt())
    compilerOptions {
        allWarningsAsErrors = true
    }
}
