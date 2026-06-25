package com.yuyuframe.pvpmod.client;

import cc.polyfrost.oneconfig.gui.OneConfigGui;
import cc.polyfrost.oneconfig.utils.gui.GuiUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Bouton "YuyuFrame Options" sur le menu Échap (GuiIngameMenu) qui ouvre
 * directement le menu OneConfig — pas de Mixin : Forge expose
 * GuiScreenEvent.InitGuiEvent.Post pour ajouter un bouton à n'importe quel
 * écran, et ActionPerformedEvent pour intercepter son clic.
 */
public class PauseMenuButton {

    private static final int BUTTON_ID = 90017;

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiIngameMenu)) return;
        event.buttonList.add(new GuiButton(BUTTON_ID, 4, 4, 130, 20, "YuyuFrame Options"));
    }

    @SubscribeEvent
    public void onActionPerformed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (!(event.gui instanceof GuiIngameMenu)) return;
        if (event.button == null || event.button.id != BUTTON_ID) return;
        GuiUtils.displayScreen(OneConfigGui.create());
    }
}
