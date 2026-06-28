package com.yuyuframe.pvpmod.client;

import com.yuyuframe.pvpmod.YuyuPvPConstants;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = YuyuPvPConstants.ID, name = YuyuPvPConstants.NAME, version = YuyuPvPConstants.VERSION)
public class YuyuPvPClient {

    @Mod.Instance(YuyuPvPConstants.ID)
    public static YuyuPvPClient INSTANCE;

    @Mod.EventHandler
    public void onInit(FMLInitializationEvent event) {
        // Un seul mod Forge (un seul jar), mais une Config = une carte dans
        // OneConfig (cf. ConfigCore.mods) — chaque feature apparaît donc
        // séparément dans le menu, comme les autres mods du pack.
        new KeystrokesConfig();
        new FpsConfig();
        new CoordsConfig();
        new PingConfig();
        new PotionEffectsConfig();
        new ArmorDurabilityConfig();
        new FovConfig();
        new HurtCamConfig();
        new CrosshairConfig();
        new LowHealthTintConfig();

        MinecraftForge.EVENT_BUS.register(new FovHandler());
        MinecraftForge.EVENT_BUS.register(new PauseMenuButton());
        MinecraftForge.EVENT_BUS.register(new CrosshairHandler());
        MinecraftForge.EVENT_BUS.register(new LowHealthTintHandler());
    }
}
