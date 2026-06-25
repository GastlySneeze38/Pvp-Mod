// Fichier de build du projet RACINE (cf. `rootProject.buildFileName` dans
// settings.gradle.kts) — déclare les versions de plugins une seule fois ici
// (avec `apply false`), les sous-projets `versions/<...>` (notre seul
// sous-projet : "1.8.9-forge") les réutilisent sans redéclarer de version.
plugins {
    kotlin("jvm") version "1.9.10" apply false
    id("org.polyfrost.multi-version.root")
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
}

// Une seule cible MC : pas de chaîne de remap multi-version à déclarer ici.
preprocess {
    "1.8.9-forge"(10809, "srg")
}
