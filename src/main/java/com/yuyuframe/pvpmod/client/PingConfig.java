package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class PingConfig extends Config {

    @HUD(name = "Ping")
    public PingHud hud = new PingHud();

    public PingConfig() {
        super(new Mod("Ping", ModType.HUD), "yuyupvp_ping.json");
        initialize();
    }
}
