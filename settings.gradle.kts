@file:Suppress("PropertyName")

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://repo.polyfrost.org/releases") // Polyfrost Gradle Toolkit (OneConfig, Loom legacy fork)
    }
    plugins {
        val pgtVersion = "0.6.5"
        id("org.polyfrost.multi-version.root") version pgtVersion
    }
}

plugins {
    // Permet à Gradle de télécharger automatiquement un JDK 8 (requis par
    // Forge 1.8.9) si aucun n'est installé localement.
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

val mod_name: String by settings

rootProject.name = mod_name
rootProject.buildFileName = "root.gradle.kts"

// Une seule cible : Forge 1.8.9 (legacy). Ajouter une ligne ici + un dossier
// versions/<version>/ si on veut un jour supporter une autre version MC.
listOf(
    "1.8.9-forge",
).forEach { version ->
    include(":$version")
    project(":$version").apply {
        projectDir = file("versions/$version")
        buildFileName = "../../build.gradle.kts"
    }
}
