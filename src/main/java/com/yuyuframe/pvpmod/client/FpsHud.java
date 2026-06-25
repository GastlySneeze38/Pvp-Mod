package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.hud.SingleTextHud;
import net.minecraft.client.Minecraft;

/**
 * Compteur FPS — remplace le compteur CPS retiré de KeystrokesHud.
 * `Minecraft.getDebugFPS()` est l'accesseur public vanilla, vérifié dans le
 * jar déobfusqué 1.8.9 (pas de Mixin nécessaire).
 */
public class FpsHud extends SingleTextHud {

    public FpsHud() {
        super("FPS", false);
    }

    @Override
    protected String getText(boolean example) {
        return (example ? 144 : Minecraft.getDebugFPS()) + " FPS";
    }
}
