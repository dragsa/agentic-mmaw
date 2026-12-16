plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.plugin.kotlin)
    implementation(libs.plugin.ktlint)
    implementation(libs.plugin.detekt)
}
