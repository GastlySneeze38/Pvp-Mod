package com.yuyuframe.pvpmod.client;

import com.yuyuframe.pvpmod.YuyuPvPConstants;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = YuyuPvPConstants.ID, name = YuyuPvPConstants.NAME, version = YuyuPvPConstants.VERSION)
public class YuyuPvPClient {

    @Mod.Instance(YuyuPvPConstants.ID)
    public static YuyuPvPClient INSTANCE;

    public static YuyuPvPConfig config;

    @Mod.EventHandler
    public void onInit(FMLInitializationEvent event) {
        // L'enregistrement de la config déclenche aussi celui du HUD
        // (cf. @HUD sur YuyuPvPConfig#keystrokesHud) — il apparaît
        // automatiquement dans le menu OneConfig (Shift droit en jeu).
        config = new YuyuPvPConfig();
        MinecraftForge.EVENT_BUS.register(new FovHandler());
    }
}
