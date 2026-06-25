package com.yuyuframe.pvpmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * FOV statique : empêche le FOV de varier quand on sprint ou qu'on est
 * ralenti (potion de lenteur). Pas de Mixin — Forge expose un event natif.
 *
 * Important : sur ce build Forge (11.15.1.2318), le FOV réellement utilisé
 * par le rendu vient de `EntityViewRenderEvent.FOVModifier`, PAS de l'ancien
 * `FOVUpdateEvent` (vérifié dans le bytecode de `ForgeHooksClient.getFOVModifier`
 * — c'est lui qui poste FOVModifier et lit `getFOV()`, FOVUpdateEvent n'est
 * jamais posté par ce chemin). Première version de ce fichier écoutait le
 * mauvais event, d'où le bug "le FOV change quand même".
 *
 * On ne fige pas bêtement à une valeur fixe (ça casserait aussi le zoom à
 * l'arc/longue-vue) : on mémorise le FOV "neutre" pendant qu'on ne sprint pas
 * et qu'aucune lenteur n'est active, puis on le réapplique uniquement quand
 * sprint/lenteur sont actifs.
 */
public class FovHandler {

    private float neutralFov = -1f;

    @SubscribeEvent
    public void onFovUpdate(EntityViewRenderEvent.FOVModifier event) {
        if (!YuyuPvPConfig.fovLockEnabled) return;

        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null) return;

        boolean sprinting = player.isSprinting();
        boolean slowed = player.isPotionActive(Potion.moveSlowdown);

        if (!sprinting && !slowed) {
            neutralFov = event.getFOV();
        } else if (neutralFov > 0f) {
            event.setFOV(neutralFov);
        }
    }
}
