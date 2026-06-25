package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * HUD coordonnées façon minihud : X/Y/Z + biome à gauche, direction (lettre +
 * indicateur fin "+"/"-") à droite sur les lignes Y et Z. Aucun Mixin —
 * juste les champs publics d'Entity/World/BiomeGenBase (vérifiés dans le jar
 * 1.8.9 déobfusqué : posX/posY/posZ, rotationYaw, getBiomeGenForCoords,
 * biomeName).
 *
 * Je n'ai pas pu voir le rendu réel en jeu : couleurs/alignement exacts sont
 * une estimation à partir de la capture d'écran fournie — à ajuster une fois
 * testé (constantes en haut du fichier).
 */
public class CoordsHud extends BasicHud {

    // `transient` indispensable — voir le commentaire équivalent dans
    // KeystrokesHud.java (Gson plante sur des champs `final` sans ça).
    private static final transient float LINE_HEIGHT = 11f;
    private static final transient float RIGHT_COL_OFFSET = 64f;
    private static final transient float FONT_SIZE = 9f;

    private static final transient OneColor LABEL_COLOR = new OneColor(255, 255, 255, 255);
    private static final transient OneColor VALUE_COLOR = new OneColor(255, 255, 255, 255);
    private static final transient OneColor BIOME_COLOR = new OneColor(85, 255, 85, 255);
    private static final transient OneColor DIR_COLOR = new OneColor(170, 220, 255, 255);

    public CoordsHud() {
        super(false, 4, 4);
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        int px, py, pz;
        String biomeName;
        float yaw, pitch;

        if (example) {
            px = 100;
            py = 70;
            pz = -100;
            biomeName = "Plains";
            yaw = 90f;
            pitch = 0f;
        } else {
            Minecraft mc = Minecraft.getMinecraft();
            Entity entity = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity() : mc.thePlayer;
            if (entity == null) return;
            px = MathHelper.floor_double(entity.posX);
            py = MathHelper.floor_double(entity.posY);
            pz = MathHelper.floor_double(entity.posZ);
            BiomeGenBase biome = entity.worldObj != null ? entity.worldObj.getBiomeGenForCoords(entity.getPosition()) : null;
            biomeName = biome != null ? biome.biomeName : "?";
            yaw = entity.rotationYaw;
            pitch = entity.rotationPitch;
        }

        float fontSize = FONT_SIZE * scale;
        float lineHeight = LINE_HEIGHT * scale;
        float rightX = x + RIGHT_COL_OFFSET * scale;

        float lineY = y + fontSize;
        drawLine(x, lineY, fontSize, "X: ", String.valueOf(px), VALUE_COLOR);
        drawText(rightX, lineY, fontSize, pitchIndicator(pitch), DIR_COLOR);
        lineY += lineHeight;
        drawLine(x, lineY, fontSize, "Y: ", String.valueOf(py), VALUE_COLOR);
        drawText(rightX, lineY, fontSize, facingLetter(yaw), DIR_COLOR);
        lineY += lineHeight;
        drawLine(x, lineY, fontSize, "Z: ", String.valueOf(pz), VALUE_COLOR);
        lineY += lineHeight;
        drawLine(x, lineY, fontSize, "Biome: ", biomeName, BIOME_COLOR);
    }

    /**
     * "--" si tu regardes à peu près à l'horizontale, "^"/"v" si tu regardes
     * nettement vers le haut/bas (seuil à 10°, ajustable).
     */
    private String pitchIndicator(float pitch) {
        if (pitch <= -10f) return "^";
        if (pitch >= 10f) return "v";
        return "--";
    }

    private void drawLine(float x, float y, float fontSize, String label, String value, OneColor valueColor) {
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            float labelWidth = nanoVGHelper.getTextWidth(vg, label, fontSize, Fonts.MINECRAFT_REGULAR);
            nanoVGHelper.drawText(vg, label, x, y, LABEL_COLOR.getRGB(), fontSize, Fonts.MINECRAFT_REGULAR);
            nanoVGHelper.drawText(vg, value, x + labelWidth, y, valueColor.getRGB(), fontSize, Fonts.MINECRAFT_REGULAR);
        });
    }

    private void drawText(float x, float y, float fontSize, String text, OneColor color) {
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) ->
                nanoVGHelper.drawText(vg, text, x, y, color.getRGB(), fontSize, Fonts.MINECRAFT_REGULAR)
        );
    }

    /**
     * Lettre cardinale — même algorithme que l'écran de debug vanilla (F3).
     * yaw=0 -> Sud, 90 -> Ouest, 180 -> Nord, 270 -> Est (sens horaire).
     */
    private String facingLetter(float yaw) {
        int direction = MathHelper.floor_double((double) (yaw * 4.0F / 360.0F) + 0.5D) & 3;
        switch (direction) {
            case 0: return "S";
            case 1: return "W";
            case 2: return "N";
            default: return "E";
        }
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return (RIGHT_COL_OFFSET + 24f) * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return (LINE_HEIGHT * 4) * scale;
    }
}
