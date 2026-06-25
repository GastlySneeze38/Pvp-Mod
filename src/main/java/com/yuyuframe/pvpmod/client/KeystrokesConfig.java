package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.HUD;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

/** Sa propre carte dans le menu OneConfig (cf. ConfigCore.mods — une carte par Mod/Config enregistré). */
public class KeystrokesConfig extends Config {

    @HUD(name = "Keystrokes")
    public KeystrokesHud hud = new KeystrokesHud();

    public KeystrokesConfig() {
        super(new Mod("Keystrokes", ModType.HUD), "yuyupvp_keystrokes.json");
        initialize();
    }
}
