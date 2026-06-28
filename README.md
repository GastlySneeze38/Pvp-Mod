# YuyuPvP

Mod Forge 1.8.9 custom : keystrokes/CPS, FOV personnalisé, couleur de coup —
tout réglable depuis le menu **OneConfig** (Shift droit en jeu), comme les
autres mods du pack PvP (`polysprint`, `hitspan`, `essential`...).

## Pourquoi ce mod et pas un Mixin direct

Aucune classe `@Mixin` dans ce projet. Toute la logique passe par :
- l'API d'event native de Forge (`FOVUpdateEvent`, `RenderGameOverlayEvent`...)
  pour lire/modifier le comportement du jeu,
- l'API de config/HUD de **OneConfig** (`cc.polyfrost.oneconfig`, génération
  0.7.11 — la même que celle déjà chargée en jeu via `polysprint`) pour
  l'interface de réglages et le rendu du HUD (drag & drop géré par OneConfig
  lui-même, pas par nous).

Mixin n'est nécessaire que quand Forge n'expose aucun event pour le point
précis où on veut intervenir. Pour les 3 features visées ici, l'API publique
suffit — et ça évite tout risque de conflit de version Mixin (cf. l'incident
avec `zume`, qui exigeait Mixin 0.8 alors que `polysprint`/OneConfig imposent
0.7.11 au démarrage).

## Structure

```
PvP-Mod/
├── build.gradle.kts        ← config Gradle (Polyfrost Loom, OneConfig, legacy Forge 1.8.9)
├── settings.gradle.kts
├── gradle.properties       ← mod_id / mod_name / mod_version à éditer ici
└── src/main/java/com/yuyuframe/pvpmod/
    ├── YuyuPvPConstants.java        ← ID/NAME/VERSION (injectés par Gradle)
    └── client/
        ├── YuyuPvPClient.java       ← point d'entrée @Mod, enregistre la config + les handlers
        ├── YuyuPvPConfig.java       ← TOUTES les options OneConfig (Switch/Slider/Color/HUD)
        ├── KeystrokesHud.java       ← HUD WASD + CPS (extends OneConfig TextHud)
        ├── FovHandler.java          ← FOVUpdateEvent (Forge natif, pas de Mixin)
        └── HitColorHandler.java     ← stub à compléter (RenderGameOverlayEvent)
```

## État actuel — à finir en dev

Je n'ai pas pu lancer Minecraft pour tester depuis cet environnement, donc :

- **Keystrokes/CPS** : logique complète (lecture des `KeyBinding` vanilla +
  comptage de clics via `KeyBinding#isPressed()`), mais jamais testée en jeu.
- **FOV** : `FovHandler` applique `fovOffset` sur `event.newfov`, mais la
  formule exacte est à vérifier — voir le `TODO` dans le fichier, `newfov`
  n'est peut-être pas en degrés bruts.
- **Couleur de coup** : juste un stub (`HitColorHandler`) — il faut d'abord
  décider précisément ce qu'on veut recolorer (croix de visée ? indicateur de
  dégâts ?) avant de l'implémenter.

## Build

```
./gradlew build
```

Première exécution lente : Gradle télécharge Forge userdev/MCP + OneConfig +
Mixin legacy. Le jar sort dans `versions/1.8.9-forge/build/libs/`.

## Tester dans le launcher

Copier le jar buildé dans le dossier `mods/` de l'instance PvP :
`%APPDATA%\YuyuFrame\.minecraft\instances\<id>\mods\`, puis relancer
l'instance depuis YuyuFrame.

## Changer le nom/id du mod

Tout est piloté par `gradle.properties` (`mod_name`, `mod_id`, `mod_version`,
`mod_archives_name`) — pas besoin de toucher au code.
