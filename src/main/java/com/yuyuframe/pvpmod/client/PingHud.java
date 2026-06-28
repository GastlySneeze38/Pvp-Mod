package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;

/**
 * Ping réseau — même style que FpsHud. `NetHandlerPlayClient.getPlayerInfo`
 * + `NetworkPlayerInfo.getResponseTime()` vérifiés dans le jar déobfusqué
 * 1.8.9 (c'est exactement ce que vanilla utilise pour l'icône de latence
 * dans la liste des joueurs Tab), pas de Mixin.
 */
public class PingHud extends BasicHud {

    private static final transient float WIDTH = 70f;
    private static final transient float HEIGHT = 18f;
    private static final transient OneColor BG = new OneColor(15, 15, 15, 160);
    private static final transient OneColor BORDER = new OneColor(255, 255, 255, 60);
    private static final transient OneColor TEXT = new OneColor(120, 200, 255, 255);

    public PingHud() {
        super(false, 4, 4);
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        int ping = example ? 999 : resolvePing();
        float w = WIDTH * scale;
        float h = HEIGHT * scale;
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, w, h, BG.getRGB(), 3f);
            nanoVGHelper.drawHollowRoundRect(vg, x, y, w, h, BORDER.getRGB(), 3f, 1f);
            nanoVGHelper.drawCenteredText(vg, ping + " ms", x + w / 2f, y + h / 2f, TEXT.getRGB(), h * 0.5f, Fonts.MINECRAFT_BOLD);
        });
    }

    private int resolvePing() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return 0;
        NetHandlerPlayClient netHandler = mc.getNetHandler();
        if (netHandler == null) return 0;
        NetworkPlayerInfo info = netHandler.getPlayerInfo(mc.thePlayer.getUniqueID());
        return info != null ? info.getResponseTime() : 0;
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
