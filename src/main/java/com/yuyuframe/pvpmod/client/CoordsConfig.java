package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class CoordsConfig extends Config {

    @HUD(name = "Coordonnées")
    public CoordsHud hud = new CoordsHud();

    public CoordsConfig() {
        super(new Mod("Coordonnées", ModType.HUD), "yuyupvp_coords.json");
        initialize();
    }
}
