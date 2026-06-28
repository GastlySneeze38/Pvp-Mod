package com.yuyuframe.pvpmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * FOV personnalisé — fixe la base (`gameSettings.fovSetting`, confirmé
 * fonctionnel). Le sprint/ralenti est neutralisé séparément par
 * `com.yuyuframe.pvpmod.mixin.MixinEntityRenderer` (le seul vrai Mixin du
 * projet — les tentatives par event/tick externes perdaient systématiquement
 * la course contre le recalcul interne de Minecraft).
 */
public class FovHandler {

    private float savedVanillaFov = -1f;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;
        GameSettings settings = mc.gameSettings;

        if (FovConfig.fovOverrideEnabled) {
            if (savedVanillaFov < 0f) savedVanillaFov = settings.fovSetting;
            settings.fovSetting = FovConfig.fovValue;
        } else if (savedVanillaFov >= 0f) {
            settings.fovSetting = savedVanillaFov;
            savedVanillaFov = -1f;
        }
    }
}
