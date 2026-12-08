package io.github.tblggamin.combatated.client.mixin.low_shield_fire;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tblggamin.combatated.client.low_shield_fire.LowShieldFire;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Moves the first-person shield down, in the arm's space after vanilla's hand transforms. Two injects around the item
 * submit instead of a wrap: a wrap boxes the int arguments on every call.
 */
//? if >=26.3 {
@Mixin(net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer.class)
//?} else
/*@Mixin(net.minecraft.client.renderer.ItemInHandRenderer.class)*/
abstract class FirstPersonItemMixin {
    //? if >=26.3 {
    private static final String SUBMIT_ITEM =
            "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V";
    //?} else {
    /*private static final String SUBMIT_ITEM =
            "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";
    */
    //?}

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = SUBMIT_ITEM))
    private void combatated$lowerShield(
            CallbackInfo unusedCallback,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) PoseStack pose) {
        float offset = LowShieldFire.shieldOffset(stack);
        if (offset != 0.0F) {
            pose.pushPose();
            pose.translate(0.0F, -offset, 0.0F);
        }
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = SUBMIT_ITEM, shift = At.Shift.AFTER))
    private void combatated$restoreShield(
            CallbackInfo unusedCallback,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) PoseStack pose) {
        if (LowShieldFire.shieldOffset(stack) != 0.0F) {
            pose.popPose();
        }
    }
}
