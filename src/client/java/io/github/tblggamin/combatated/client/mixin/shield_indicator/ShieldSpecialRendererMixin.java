package io.github.tblggamin.combatated.client.mixin.shield_indicator;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tblggamin.combatated.client.shield_indicator.ShieldIndicator;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShieldSpecialRenderer.class)
public class ShieldSpecialRendererMixin {
    // The descriptor picks the typed method over its bridge submit(Object, ...).
    @Inject(
            method =
                    "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V",
            at = @At("TAIL"))
    private void combatated$outlinePlate(
            @Nullable DataComponentMap unusedComponents,
            PoseStack pose,
            SubmitNodeCollector collector,
            int unusedLight,
            int unusedOverlay,
            boolean unusedFoil,
            int unusedOutlineColor,
            CallbackInfo unusedCallback) {
        ShieldIndicator.submitOutline(pose, collector);
    }
}
