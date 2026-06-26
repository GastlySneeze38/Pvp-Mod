package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class LowHealthTintConfig extends Config {

    @Switch(name = "Teinte vie basse", description = "Teinte l'écran (rouge par défaut) quand ta vie descend sous le seuil.")
    public static boolean enabled = false;

    @Slider(name = "Seuil (% de vie)", min = 5f, max = 100f, step = 5)
    public static float threshold = 30f;

    @Slider(name = "Opacité max (%)", min = 5f, max = 100f, step = 5)
    public static float maxOpacityPercent = 35f;

    @Slider(name = "Largeur du dégradé (% écran)", min = 10f, max = 50f, step = 5)
    public static float vignetteWidthPercent = 25f;

    @Color(name = "Couleur", allowAlpha = false)
    public static OneColor color = new OneColor(255, 0, 0, 255);

    public LowHealthTintConfig() {
        super(new Mod("Teinte vie basse", ModType.PVP), "yuyupvp_lowhealthtint.json");
        initialize();
    }
}
