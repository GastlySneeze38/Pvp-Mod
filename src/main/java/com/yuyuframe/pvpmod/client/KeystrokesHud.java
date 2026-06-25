package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

/**
 * HUD keystrokes graphique façon Lunar/Badlion — des boîtes pleines au lieu
 * de texte, pas de compteur (CPS retiré, voir compteur FPS séparé dans
 * FpsHud). Géré entièrement par OneConfig (drag & drop, échelle, activation
 * depuis le menu OneConfig), aucun Mixin : on lit juste les KeyBinding
 * vanilla exposées publiquement par Forge.
 */
public class KeystrokesHud extends BasicHud {

    @Switch(name = "Afficher la barre d'espace")
    public boolean showSpaceKey = true;

    // `transient` indispensable : OneConfig sérialise tous les champs (y
    // compris privés/statiques) via Gson pour sauvegarder la config, et Gson
    // plante en essayant d'écrire dans un champ `final` au chargement. Sans
    // `transient`, ça crash le jeu au démarrage (vécu : IllegalAccessException
    // sur KeystrokesHud.BOX).
    private static final transient float BOX = 20f;
    private static final transient float GAP = 2f;
    private static final transient OneColor IDLE_BG = new OneColor(15, 15, 15, 160);
    private static final transient OneColor PRESSED_BG = new OneColor(255, 255, 255, 220);
    private static final transient OneColor IDLE_TEXT = new OneColor(255, 255, 255, 255);
    private static final transient OneColor PRESSED_TEXT = new OneColor(10, 10, 10, 255);

    public KeystrokesHud() {
        super(false, 4, 4);
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        Minecraft mc = Minecraft.getMinecraft();
        boolean w = example || mc.gameSettings.keyBindForward.isKeyDown();
        boolean a = example || mc.gameSettings.keyBindLeft.isKeyDown();
        boolean s = example || mc.gameSettings.keyBindBack.isKeyDown();
        boolean d = example || mc.gameSettings.keyBindRight.isKeyDown();
        boolean space = example || mc.gameSettings.keyBindJump.isKeyDown();

        float box = BOX * scale;
        float gap = GAP * scale;

        drawKey(x + box + gap, y, box, "W", w);
        drawKey(x, y + box + gap, box, "A", a);
        drawKey(x + box + gap, y + box + gap, box, "S", s);
        drawKey(x + 2 * (box + gap), y + box + gap, box, "D", d);
        if (showSpaceKey) {
            drawSpaceKey(x, y + 2 * (box + gap), 3 * box + 2 * gap, box, space);
        }
    }

    private void drawKey(float x, float y, float size, String label, boolean pressed) {
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        OneColor bg = pressed ? PRESSED_BG : IDLE_BG;
        OneColor text = pressed ? PRESSED_TEXT : IDLE_TEXT;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, size, size, bg.getRGB(), 3f);
            nanoVGHelper.drawCenteredText(vg, label, x + size / 2f, y + size / 2f, text.getRGB(), size * 0.55f, Fonts.MINECRAFT_BOLD);
        });
    }

    private void drawSpaceKey(float x, float y, float width, float height, boolean pressed) {
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        OneColor bg = pressed ? PRESSED_BG : IDLE_BG;
        nanoVGHelper.setupAndDraw(true, (vg) ->
                nanoVGHelper.drawRoundedRect(vg, x, y, width, height, bg.getRGB(), 3f)
        );
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return (3 * BOX + 2 * GAP) * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        int rows = showSpaceKey ? 3 : 2;
        return (rows * BOX + (rows - 1) * GAP) * scale;
    }
}
