package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Teinte l'écran (par défaut rouge) quand la vie descend sous un seuil
 * réglable — vignette aux bords, centre clair pour viser.
 *
 * Historique : une version précédente appelait directement `nvgBoxGradient`
 * (NanoVG natif, pas exposé par le wrapper OneConfig) pour un vrai dégradé
 * circulaire — ça a fait crasher le jeu sans aucun message d'erreur, signe
 * d'un crash natif (très probablement les structs `NVGColor`/`NVGPaint`
 * alloués à chaque frame sans jamais être libérés — fuite de mémoire native
 * — ou un décalage de version entre la lib compilée et celle réellement
 * chargée par OneConfig en jeu, impossible à vérifier sans pouvoir lancer le
 * jeu moi-même). Je suis revenu sur UNIQUEMENT les méthodes du wrapper
 * OneConfig (`NanoVGHelper`), déjà utilisées partout ailleurs dans ce mod
 * sans le moindre souci — 4 bandes en dégradé avec coins arrondis pour
 * adoucir l'aspect carré, moins joli qu'un vrai cercle mais fiable.
 *
 * Toujours pas de Mixin : `RenderGameOverlayEvent.Post` + `ElementType.ALL`.
 */
public class LowHealthTintHandler {

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!LowHealthTintConfig.enabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        float maxHealth = mc.thePlayer.getMaxHealth();
        if (maxHealth <= 0f) return;
        float healthPercent = mc.thePlayer.getHealth() / maxHealth * 100f;
        float threshold = LowHealthTintConfig.threshold;
        if (healthPercent >= threshold) return;

        float ratio = 1f - (healthPercent / threshold); // 0 au seuil, 1 à 0 PV
        ratio = Math.max(0f, Math.min(1f, ratio));
        float maxOpacity = LowHealthTintConfig.maxOpacityPercent / 100f;
        int alpha = (int) (ratio * maxOpacity * 255f);
        if (alpha <= 0) return;

        int rgb = LowHealthTintConfig.color.getRGB() & 0x00FFFFFF;
        int edgeColor = (alpha << 24) | rgb;
        int transparent = rgb; // même couleur, alpha = 0

        ScaledResolution res = event.resolution;
        int width = res.getScaledWidth();
        int height = res.getScaledHeight();
        float vSize = Math.min(width, height) * (LowHealthTintConfig.vignetteWidthPercent / 100f);

        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawGradientRect(vg, 0, 0, width, vSize, edgeColor, transparent, NanoVGHelper.GradientDirection.DOWN);
            nanoVGHelper.drawGradientRect(vg, 0, height - vSize, width, vSize, transparent, edgeColor, NanoVGHelper.GradientDirection.DOWN);
            nanoVGHelper.drawGradientRect(vg, 0, 0, vSize, height, edgeColor, transparent, NanoVGHelper.GradientDirection.RIGHT);
            nanoVGHelper.drawGradientRect(vg, width - vSize, 0, vSize, height, transparent, edgeColor, NanoVGHelper.GradientDirection.RIGHT);
        });
    }
}
