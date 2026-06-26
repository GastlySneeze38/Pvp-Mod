package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class HurtCamConfig extends Config {

    @Switch(
            name = "Désactiver le hurt cam",
            description = "Supprime le tremblement/inclinaison de la caméra quand tu prends des dégâts — stabilise la visée en combat."
    )
    public static boolean disableHurtCam = false;

    public HurtCamConfig() {
        super(new Mod("Hurt Cam", ModType.PVP), "yuyupvp_hurtcam.json");
        initialize();
    }
}
