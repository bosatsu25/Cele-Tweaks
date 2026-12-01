pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        // Loom's own dependencies (gson, asm, ...) come from Maven Central; the Fabric Maven does not
        // mirror all of them. Google's mirror of Central is asked before the plugin portal and Central
        // itself: Gradle moves on to the next repository only after a 404, while any other HTTP error
        // fails the whole resolution. Central's edge answered 404 for artifacts it holds (2026-11-19)
        // and 429 Too Many Requests (2026-12-01), and the plugin portal redirects to that same edge.
        // The mirror has no rate limit for anonymous reads; the two below catch what it lacks.
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "cele-tweaks"

// One subproject per supported Minecraft version. Each compiles src/main plus its own
// src/mc<version> overlay (see gradle/common.gradle). `-Pmc=26.3` limits the build to one version.
val supported = listOf("26.1.2", "26.2", "26.3")
val only = providers.gradleProperty("mc").orNull
for (mc in supported) {
    if (only != null && only != mc) continue
    include(":$mc")
    project(":$mc").projectDir = file("versions/$mc")
}
