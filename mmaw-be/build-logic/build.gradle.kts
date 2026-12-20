// Applies the linters directly: it cannot use the convention plugins it builds.
plugins {
    `kotlin-dsl`
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

ktlint {
    filter {
        // `kotlin-dsl` generates accessors there and adds them to the source set.
        exclude { it.file.startsWith(layout.buildDirectory.get().asFile) }
    }
}

dependencies {
    implementation(libs.detekt.gradle.plugin)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.kotlin.serialization.gradle.plugin)
    implementation(libs.ktlint.gradle.plugin)
}
