package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Crosshair custom — pas de Mixin : Forge annule proprement le rendu vanilla
 * via `RenderGameOverlayEvent.Pre` (vérifié dans le bytecode de
 * `GuiIngameForge.renderCrosshairs` : si l'event Pre est annulé, la méthode
 * retourne avant de dessiner quoi que ce soit).
 *
 * Deux modes : croix procédurale dessinée selon les réglages OneConfig
 * (taille/épaisseur/espacement/couleur/point), ou image PNG fournie par
 * chemin de fichier (chargée une fois via `DynamicTexture`, mise en cache
 * jusqu'à changement du chemin).
 */
public class CrosshairHandler {

    private static final ResourceLocation TEXTURE_LOCATION = new ResourceLocation("yuyupvp", "dynamic/crosshair");

    private String loadedPath = null;
    private int imageWidth;
    private int imageHeight;
    private boolean loadFailed = false;

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        if (!CrosshairConfig.enabled) return;
        event.setCanceled(true);

        ScaledResolution res = event.resolution;
        int cx = res.getScaledWidth() / 2;
        int cy = res.getScaledHeight() / 2;

        if (CrosshairConfig.useImage) {
            drawImageCrosshair(cx, cy);
        } else {
            drawProceduralCrosshair(cx, cy);
        }
    }

    private void drawProceduralCrosshair(int cx, int cy) {
        float size = CrosshairConfig.size;
        float thickness = CrosshairConfig.thickness;
        float gap = CrosshairConfig.gap;
        int rgb = CrosshairConfig.color.getRGB();
        boolean dot = CrosshairConfig.dotMode;

        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            if (dot) {
                nanoVGHelper.drawRoundedRect(vg, cx - thickness, cy - thickness, thickness * 2, thickness * 2, rgb, thickness);
                return;
            }
            nanoVGHelper.drawRect(vg, cx - size - gap, cy - thickness / 2f, size, thickness, rgb);
            nanoVGHelper.drawRect(vg, cx + gap, cy - thickness / 2f, size, thickness, rgb);
            nanoVGHelper.drawRect(vg, cx - thickness / 2f, cy - size - gap, thickness, size, rgb);
            nanoVGHelper.drawRect(vg, cx - thickness / 2f, cy + gap, thickness, size, rgb);
        });
    }

    private void drawImageCrosshair(int cx, int cy) {
        String path = CrosshairConfig.imagePath;
        if (path == null || path.isEmpty()) return;
        if (loadFailed && path.equals(loadedPath)) return;

        if (!path.equals(loadedPath)) {
            try {
                BufferedImage image = ImageIO.read(new File(path));
                DynamicTexture texture = new DynamicTexture(image);
                Minecraft.getMinecraft().getTextureManager().loadTexture(TEXTURE_LOCATION, texture);
                imageWidth = image.getWidth();
                imageHeight = image.getHeight();
                loadedPath = path;
                loadFailed = false;
            } catch (Exception e) {
                loadFailed = true;
                loadedPath = path;
                return;
            }
        }

        int size = (int) (CrosshairConfig.size * 2);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE_LOCATION);
        Gui.drawScaledCustomSizeModalRect(cx - size / 2, cy - size / 2, 0, 0, imageWidth, imageHeight, size, size, imageWidth, imageHeight);
        GlStateManager.disableBlend();
    }
}
