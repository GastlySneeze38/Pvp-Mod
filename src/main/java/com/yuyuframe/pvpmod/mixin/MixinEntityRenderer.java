package com.yuyuframe.pvpmod.mixin;

import com.yuyuframe.pvpmod.client.FovConfig;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Seul vrai Mixin du projet — tout le reste de YuyuPvP n'en a pas besoin
 * (events Forge natifs partout), mais ici on n'a pas le choix : le FOV
 * sprint/ralenti (`fovModifierHand`/`HandPrev`) est recalculé une fois par
 * tick par `updateFovModifierHand()`, et toute tentative de le neutraliser
 * depuis l'extérieur (TickEvent, RenderTickEvent) revenait à faire la course
 * contre cet appel interne — sans jamais gagner de façon fiable.
 *
 * En injectant directement à la fin de `updateFovModifierHand()`, on
 * s'exécute systématiquement APRÈS le calcul vanilla, dans la même méthode
 * — donc plus de course, plus de dépendance à l'ordre des events.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {

    @Shadow
    private float fovModifierHand;

    @Shadow
    private float fovModifierHandPrev;

    @Inject(method = "updateFovModifierHand", at = @At("TAIL"))
    private void yuyupvp$neutralizeSprintFov(CallbackInfo ci) {
        if (!FovConfig.fovOverrideEnabled) return;
        this.fovModifierHand = 1.0f;
        this.fovModifierHandPrev = 1.0f;
    }
}
