package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Color;
import cc.polyfrost.oneconfig.config.annotations.Slider;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.annotations.Text;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class CrosshairConfig extends Config {

    @Switch(name = "Crosshair personnalisé", description = "Remplace la croix de visée vanilla.")
    public static boolean enabled = false;

    @Switch(name = "Utiliser une image", description = "Désactivé = croix dessinée selon les réglages ci-dessous.")
    public static boolean useImage = false;

    @Text(name = "Chemin de l'image (PNG)", description = "Chemin absolu vers le fichier, ex: C:\\Users\\toi\\Images\\crosshair.png")
    public static String imagePath = "";

    @Slider(name = "Taille", min = 1f, max = 64f, step = 1)
    public static float size = 16f;

    @Slider(name = "Épaisseur", min = 1f, max = 6f, step = 1)
    public static float thickness = 2f;

    @Slider(name = "Espacement central", min = 0f, max = 16f, step = 1)
    public static float gap = 3f;

    @Switch(name = "Point au lieu d'une croix")
    public static boolean dotMode = false;

    @Color(name = "Couleur")
    public static OneColor color = new OneColor(255, 255, 255, 255);

    public CrosshairConfig() {
        super(new Mod("Crosshair", ModType.PVP), "yuyupvp_crosshair.json");
        initialize();
    }
}
