package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.hud.BasicHud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Casque/plastron/jambières/bottes + objet en main, avec leur durabilité
 * restante affichée en chiffres. Icônes = vrai rendu d'item vanilla
 * (`RenderItem.renderItemAndEffectIntoGUI`, la même méthode que la barre
 * d'objets), pas une icône dessinée à la main.
 *
 * `getCurrentArmor(0..3)` = bottes, jambières, plastron, casque (ordre
 * vérifié dans le jar 1.8.9 déobfusqué) ; on les affiche casque en premier
 * pour matcher l'ordre visuel habituel (haut vers bas).
 */
public class ArmorDurabilityHud extends BasicHud {

    private static final transient float SLOT = 20f;
    private static final transient float GAP = 3f;
    private static final transient OneColor TEXT_COLOR = new OneColor(255, 255, 255, 255);

    public ArmorDurabilityHud() {
        super(false, 4, 4);
    }

    @Override
    public void draw(UMatrixStack matrices, float x, float y, float scale, boolean example) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack helmet, chest, legs, boots, held;
        if (example) {
            helmet = new ItemStack(Items.diamond_helmet);
            chest = new ItemStack(Items.diamond_chestplate);
            legs = new ItemStack(Items.diamond_leggings);
            boots = new ItemStack(Items.diamond_boots);
            held = new ItemStack(Items.diamond_sword);
        } else if (mc.thePlayer != null) {
            helmet = mc.thePlayer.getCurrentArmor(3);
            chest = mc.thePlayer.getCurrentArmor(2);
            legs = mc.thePlayer.getCurrentArmor(1);
            boots = mc.thePlayer.getCurrentArmor(0);
            held = mc.thePlayer.getHeldItem();
        } else {
            return;
        }

        float slot = SLOT * scale;
        float gap = GAP * scale;
        float rowY = y;

        rowY = drawSlot(x, rowY, slot, gap, helmet, example);
        rowY = drawSlot(x, rowY, slot, gap, chest, example);
        rowY = drawSlot(x, rowY, slot, gap, legs, example);
        rowY = drawSlot(x, rowY, slot, gap, boots, example);
        drawSlot(x, rowY, slot, gap, held, example);
    }

    private float drawSlot(float x, float y, float slot, float gap, ItemStack stack, boolean example) {
        if (stack == null) return y;

        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        Minecraft.getMinecraft().getRenderItem().renderItemAndEffectIntoGUI(stack, (int) x, (int) y);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();

        if (stack.isItemStackDamageable()) {
            int remaining = stack.getMaxDamage() - stack.getItemDamage();
            String text = String.valueOf(remaining);
            NanoVGHelper nanoVGHelper = NanoVGHelper.INSTANCE;
            nanoVGHelper.setupAndDraw(true, (vg) ->
                    nanoVGHelper.drawText(vg, text, x + slot + 4f, y + slot * 0.7f, TEXT_COLOR.getRGB(), slot * 0.55f, Fonts.MINECRAFT_BOLD)
            );
        }

        return y + slot + gap;
    }

    @Override
    protected float getWidth(float scale, boolean example) {
        return 70f * scale;
    }

    @Override
    protected float getHeight(float scale, boolean example) {
        return (5 * SLOT + 4 * GAP) * scale;
    }
}
