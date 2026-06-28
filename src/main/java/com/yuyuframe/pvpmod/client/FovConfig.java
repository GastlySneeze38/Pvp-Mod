package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class FovConfig extends Config {

    @Switch(
            name = "FOV personnalisé",
            description = "Remplace complètement le calcul de FOV vanilla (sprint, ralenti, réglage vanilla) par la valeur ci-dessous."
    )
    public static boolean fovOverrideEnabled = false;

    @Slider(name = "FOV", min = 30f, max = 110f, step = 1)
    public static float fovValue = 90f;

    public FovConfig() {
        super(new Mod("FOV", ModType.PVP), "yuyupvp_fov.json");
        initialize();
    }
}
