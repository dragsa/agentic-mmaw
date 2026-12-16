plugins {
    kotlin("jvm")
    id("org.jlleitschuh.gradle.ktlint")
    id("io.gitlab.arturbosch.detekt")
}

val libs = the<VersionCatalogsExtension>().named("libs")
val jdk = libs.findVersion("jdk").get()

kotlin {
    jvmToolchain(jdk.requiredVersion.toInt())
    compilerOptions {
        allWarningsAsErrors = true
    }
}

detekt {
    buildUponDefaultConfig = true
}

dependencies {
    testImplementation(libs.findLibrary("kotest-runner").get())
    testImplementation(libs.findLibrary("kotest-assertions").get())
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // `./gradlew test --tests X` runs in every module, and only one of them has X.
    filter.isFailOnNoMatchingTests = false
}
