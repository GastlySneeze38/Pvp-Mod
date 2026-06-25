package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class ArmorDurabilityConfig extends Config {

    @HUD(name = "Armure/Durabilité")
    public ArmorDurabilityHud hud = new ArmorDurabilityHud();

    public ArmorDurabilityConfig() {
        super(new Mod("Armure/Durabilité", ModType.HUD), "yuyupvp_armor_durability.json");
        initialize();
    }
}
