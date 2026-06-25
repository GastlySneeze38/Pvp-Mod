package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;

/**
 * Compteur FPS — boîte avec bordure façon Lunar/Badlion (même style que
 * KeystrokesHud/PingHud). `Minecraft.getDebugFPS()` vérifié dans le jar
 * déobfusqué 1.8.9, pas de Mixin.
 */
public class FpsHud extends BasicHud {

    private static final transient float WIDTH = 70f;
    private static final transient float HEIGHT = 18f;
    private static final transient OneColor BG = new OneColor(15, 15, 15, 160);
    private static final transient OneColor BORDER = new OneColor(255, 255, 255, 60);
    private static final transient OneColor TEXT = new OneColor(120, 200, 255, 255);

    public FpsHud() {
        super(false, 4, 4);
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        int fps = example ? 999 : Minecraft.getDebugFPS();
        float w = WIDTH * scale;
        float h = HEIGHT * scale;
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, w, h, BG.getRGB(), 3f);
            nanoVGHelper.drawHollowRoundRect(vg, x, y, w, h, BORDER.getRGB(), 3f, 1f);
            nanoVGHelper.drawCenteredText(vg, fps + " FPS", x + w / 2f, y + h / 2f, TEXT.getRGB(), h * 0.5f, Fonts.MINECRAFT_BOLD);
        });
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return WIDTH * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return HEIGHT * scale;
    }
}
