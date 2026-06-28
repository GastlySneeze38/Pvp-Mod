package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class PotionEffectsConfig extends Config {

    @HUD(name = "Effets de potion")
    public PotionEffectsHud hud = new PotionEffectsHud();

    public PotionEffectsConfig() {
        super(new Mod("Effets de potion", ModType.HUD), "yuyupvp_potion_effects.json");
        initialize();
    }
}
