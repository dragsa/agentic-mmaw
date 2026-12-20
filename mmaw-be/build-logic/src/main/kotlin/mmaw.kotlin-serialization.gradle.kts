// kotlinx.serialization, for modules that declare @Serializable types.
plugins {
    id("mmaw.kotlin-module")
    kotlin("plugin.serialization")
}

private val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    // `api`: the generated serializers are part of what these types expose.
    api(libs.findLibrary("serialization-core").get())
}
