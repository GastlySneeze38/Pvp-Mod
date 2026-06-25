package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class FpsConfig extends Config {

    @HUD(name = "FPS")
    public FpsHud hud = new FpsHud();

    public FpsConfig() {
        super(new Mod("FPS", ModType.HUD), "yuyupvp_fps.json");
        initialize();
    }
}
