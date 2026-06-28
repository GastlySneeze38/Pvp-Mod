package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;

import java.util.ArrayList;
import java.util.List;

/**
 * Liste des effets de potion actifs — icône (pastille de la couleur du
 * liquide de la potion, `Potion.getLiquidColor()`), nom traduit + niveau en
 * chiffres romains, temps restant.
 *
 * Je n'ai pas pu reproduire l'icône exacte vanilla (sa feuille de sprites a
 * des coordonnées UV que je n'ai pas pu vérifier visuellement depuis cet
 * environnement) — j'utilise une pastille de couleur à la place, fiable et
 * lisible mais visuellement différente de l'icône d'origine du jeu.
 */
public class PotionEffectsHud extends BasicHud {

    private static final transient String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
    private static final transient float LINE_HEIGHT = 16f;
    private static final transient float ICON_SIZE = 12f;
    private static final transient float WIDTH = 130f;
    private static final transient OneColor NAME_COLOR = new OneColor(255, 255, 255, 255);
    private static final transient OneColor TIME_COLOR = new OneColor(170, 170, 170, 255);

    public PotionEffectsHud() {
        super(false, 4, 4);
    }

    private List<PotionEffect> activeEffects(boolean example) {
        List<PotionEffect> effects = new ArrayList<>();
        if (example) {
            effects.add(new PotionEffect(Potion.moveSpeed.id, 20, 1));
            effects.add(new PotionEffect(Potion.moveSlowdown.id, 40, 1));
            return effects;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return effects;
        effects.addAll(mc.thePlayer.getActivePotionEffects());
        return effects;
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        List<PotionEffect> effects = activeEffects(example);
        float lineY = y;
        for (PotionEffect effect : effects) {
            drawEffect(x, lineY, scale, effect);
            lineY += LINE_HEIGHT * scale;
        }
    }

    private void drawEffect(float x, float y, float scale, PotionEffect effect) {
        Potion potion = Potion.potionTypes[effect.getPotionID()];
        if (potion == null) return;

        String baseName = StatCollector.translateToLocal(potion.getName());
        int amplifier = effect.getAmplifier();
        final String name = (amplifier > 0 && amplifier <= ROMAN.length) ? baseName + " " + ROMAN[amplifier - 1] : baseName;

        int seconds = effect.getDuration() / 20;
        final String time = (seconds >= 60 ? (seconds / 60) + "m " : "") + (seconds % 60) + "s";

        float iconSize = ICON_SIZE * scale;
        OneColor iconColor = new OneColor((potion.getLiquidColor() >> 16) & 0xFF, (potion.getLiquidColor() >> 8) & 0xFF, potion.getLiquidColor() & 0xFF, 255);

        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, iconSize, iconSize, iconColor.getRGB(), iconSize / 2f);
            nanoVGHelper.drawText(vg, name, x + iconSize + 4f * scale, y + iconSize * 0.5f, NAME_COLOR.getRGB(), iconSize * 0.8f, Fonts.MINECRAFT_BOLD);
            nanoVGHelper.drawText(vg, time, x + iconSize + 4f * scale, y + iconSize * 1.4f, TIME_COLOR.getRGB(), iconSize * 0.7f, Fonts.MINECRAFT_REGULAR);
        });
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return WIDTH * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return LINE_HEIGHT * Math.max(1, activeEffects(example).size()) * scale;
    }
}
