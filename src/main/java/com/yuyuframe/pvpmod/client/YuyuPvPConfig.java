package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import com.yuyuframe.pvpmod.YuyuPvPConstants;

/**
 * Point d'entrée unique des réglages — tout apparaît dans le menu OneConfig
 * (Shift droit en jeu). Les `category()` sur chaque option génèrent les
 * étiquettes en haut de la page (rendu automatique par OneConfig, même
 * mécanisme que les autres mods du pack).
 */
public class YuyuPvPConfig extends Config {

    @HUD(name = "Keystrokes", category = "HUD")
    public KeystrokesHud keystrokesHud = new KeystrokesHud();

    @HUD(name = "FPS", category = "HUD")
    public FpsHud fpsHud = new FpsHud();

    @HUD(name = "Coordonnées", category = "HUD")
    public CoordsHud coordsHud = new CoordsHud();

    @Switch(
            name = "FOV statique",
            description = "Empêche le FOV de changer quand tu sprint ou que tu es ralenti.",
            category = "Gameplay"
    )
    public static boolean fovLockEnabled = false;

    public YuyuPvPConfig() {
        super(new Mod(YuyuPvPConstants.NAME, ModType.PVP), YuyuPvPConstants.ID + ".json");
        initialize();
    }
}
