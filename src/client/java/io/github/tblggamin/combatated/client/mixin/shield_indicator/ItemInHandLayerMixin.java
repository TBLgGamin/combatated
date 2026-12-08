package io.github.tblggamin.combatated.client.mixin.shield_indicator;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.tblggamin.combatated.client.shield_indicator.ShieldIndicator;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Two injects around the item submit instead of a wrap: a wrap boxes the int arguments on every call.
@Mixin(ItemInHandLayer.class)
public class ItemInHandLayerMixin {
    private static final String SUBMIT =
            "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V";

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = SUBMIT))
    private void combatated$beginShield(
            CallbackInfo unusedCallback,
            @Local(argsOnly = true) ArmedEntityRenderState state,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) HumanoidArm arm) {
        ShieldIndicator.begin(state, stack, arm);
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = SUBMIT, shift = At.Shift.AFTER))
    private void combatated$endShield(CallbackInfo unusedCallback) {
        ShieldIndicator.end();
    }
}
