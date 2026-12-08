package io.github.tblggamin.combatated.client.mixin.low_shield_fire;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tblggamin.combatated.client.low_shield_fire.LowShieldFire;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
    // The collector copies the pose on submit, so the translation only affects the fire.
    @WrapOperation(
            method = "submitFire",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V"))
    private static void combatated$lowerFire(
            SubmitNodeCollector collector,
            PoseStack pose,
            RenderType type,
            SubmitNodeCollector.CustomGeometryRenderer renderer,
            Operation<Void> original) {
        pose.pushPose();
        pose.translate(0.0F, -LowShieldFire.fireOffset(), 0.0F);
        original.call(collector, pose, type, renderer);
        pose.popPose();
    }
}
