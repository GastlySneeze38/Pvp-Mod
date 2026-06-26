package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayDeque;

/**
 * HUD keystrokes graphique façon Lunar/Badlion — boîtes avec bordure, label
 * de touche LU DYNAMIQUEMENT (pas figé "WASD" : un joueur en ZQSD voit ZQSD),
 * + compteurs CPS clic gauche/droit séparés. Géré entièrement par OneConfig
 * (drag & drop, échelle), aucun Mixin : juste les KeyBinding vanilla.
 *
 * CPS corrigé : `KeyBinding.isPressed()` est une méthode à UN SEUL
 * consommateur (un compteur interne qui se décrémente à chaque appel) —
 * vanilla l'utilise déjà lui-même en interne (dans sa boucle de tick, 20/s)
 * pour déclencher l'attaque réelle. Notre HUD l'appelait aussi, mais depuis
 * `draw()` (à la fréquence des frames, bien plus haute) — les deux se
 * volaient mutuellement les clics, donc notre compteur ne voyait jamais
 * grand-chose. Fix : lire l'état brut de la souris (LWJGL `Mouse`,
 * indépendant de tout système vanilla) et détecter nous-mêmes les fronts
 * montants (transition relâché → appuyé).
 */
public class KeystrokesHud extends BasicHud {

    @Switch(name = "Afficher la barre d'espace")
    public boolean showSpaceKey = true;

    private static final transient float BOX = 20f;
    private static final transient float GAP = 2f;
    private static final transient float CPS_BOX_W = 32f;
    private static final transient float CPS_BOX_H = 24f;
    private static final transient OneColor IDLE_BG = new OneColor(15, 15, 15, 160);
    private static final transient OneColor BORDER = new OneColor(255, 255, 255, 60);
    private static final transient OneColor PRESSED_BG = new OneColor(255, 255, 255, 220);
    private static final transient OneColor IDLE_TEXT = new OneColor(255, 255, 255, 255);
    private static final transient OneColor PRESSED_TEXT = new OneColor(10, 10, 10, 255);
    private static final transient OneColor CPS_LABEL = new OneColor(170, 220, 255, 255);

    private final transient ArrayDeque<Long> leftClicks = new ArrayDeque<>();
    private final transient ArrayDeque<Long> rightClicks = new ArrayDeque<>();
    private transient boolean prevLeftDown = false;
    private transient boolean prevRightDown = false;

    public KeystrokesHud() {
        super(false, 4, 4);
    }

    private static String keyLabel(KeyBinding bind) {
        int code = bind.getKeyCode();
        if (code < 0) return "M" + (-code - 100); // bouton souris encodé négativement (rare pour WASD)
        String name = Keyboard.getKeyName(code);
        return name == null || name.isEmpty() ? "?" : name;
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        Minecraft mc = Minecraft.getMinecraft();
        KeyBinding forward = mc.gameSettings.keyBindForward;
        KeyBinding left = mc.gameSettings.keyBindLeft;
        KeyBinding back = mc.gameSettings.keyBindBack;
        KeyBinding right = mc.gameSettings.keyBindRight;
        KeyBinding jump = mc.gameSettings.keyBindJump;

        if (!example) {
            boolean leftDown = Mouse.isButtonDown(0);
            if (leftDown && !prevLeftDown) leftClicks.addLast(System.currentTimeMillis());
            prevLeftDown = leftDown;

            boolean rightDown = Mouse.isButtonDown(1);
            if (rightDown && !prevRightDown) rightClicks.addLast(System.currentTimeMillis());
            prevRightDown = rightDown;
        }
        long now = System.currentTimeMillis();
        trimOld(leftClicks, now);
        trimOld(rightClicks, now);

        float box = BOX * scale;
        float gap = GAP * scale;

        drawKey(x + box + gap, y, box, keyLabel(forward), example || forward.isKeyDown());
        drawKey(x, y + box + gap, box, keyLabel(left), example || left.isKeyDown());
        drawKey(x + box + gap, y + box + gap, box, keyLabel(back), example || back.isKeyDown());
        drawKey(x + 2 * (box + gap), y + box + gap, box, keyLabel(right), example || right.isKeyDown());

        float nextY = y + 2 * (box + gap);
        if (showSpaceKey) {
            drawSpaceKey(x, nextY, 3 * box + 2 * gap, box, example || jump.isKeyDown());
            nextY += box + gap;
        }

        float cpsW = CPS_BOX_W * scale;
        float cpsH = CPS_BOX_H * scale;
        drawCpsBox(x, nextY, cpsW, cpsH, "LMB", example ? 7 : leftClicks.size());
        drawCpsBox(x + cpsW + gap, nextY, cpsW, cpsH, "RMB", example ? 7 : rightClicks.size());
    }

    private void trimOld(ArrayDeque<Long> store, long now) {
        while (!store.isEmpty() && now - store.peekFirst() > 1000) {
            store.pollFirst();
        }
    }

    private void drawKey(float x, float y, float size, String label, boolean pressed) {
        OneColor bg = pressed ? PRESSED_BG : IDLE_BG;
        OneColor text = pressed ? PRESSED_TEXT : IDLE_TEXT;
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, size, size, bg.getRGB(), 3f);
            nanoVGHelper.drawHollowRoundRect(vg, x, y, size, size, BORDER.getRGB(), 3f, 1f);
            nanoVGHelper.drawCenteredText(vg, label, x + size / 2f, y + size / 2f, text.getRGB(), size * 0.5f, Fonts.MINECRAFT_BOLD);
        });
    }

    private void drawSpaceKey(float x, float y, float width, float height, boolean pressed) {
        OneColor bg = pressed ? PRESSED_BG : IDLE_BG;
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, width, height, bg.getRGB(), 3f);
            nanoVGHelper.drawHollowRoundRect(vg, x, y, width, height, BORDER.getRGB(), 3f, 1f);
        });
    }

    private void drawCpsBox(float x, float y, float width, float height, String label, int cps) {
        NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
        nanoVGHelper.setupAndDraw(true, (vg) -> {
            nanoVGHelper.drawRoundedRect(vg, x, y, width, height, IDLE_BG.getRGB(), 3f);
            nanoVGHelper.drawHollowRoundRect(vg, x, y, width, height, BORDER.getRGB(), 3f, 1f);
            nanoVGHelper.drawCenteredText(vg, label, x + width / 2f, y + height * 0.32f, CPS_LABEL.getRGB(), height * 0.32f, Fonts.MINECRAFT_BOLD);
            nanoVGHelper.drawCenteredText(vg, cps + " CPS", x + width / 2f, y + height * 0.72f, IDLE_TEXT.getRGB(), height * 0.28f, Fonts.MINECRAFT_REGULAR);
        });
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return Math.max(3 * BOX + 2 * GAP, 2 * CPS_BOX_W + GAP) * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        int keyRows = showSpaceKey ? 3 : 2;
        return (keyRows * BOX + (keyRows - 1) * GAP + GAP + CPS_BOX_H) * scale;
    }
}
