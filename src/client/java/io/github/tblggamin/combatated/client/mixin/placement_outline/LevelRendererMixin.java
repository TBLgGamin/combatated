package io.github.tblggamin.combatated.client.mixin.placement_outline;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.tblggamin.combatated.client.placement_outline.PlacementOutline;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Ordinal 0 is the black backing outline of the high contrast option, which stays as it is.
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    private static final String SUBMIT_HIT_OUTLINE =
            "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V";

    @ModifyArg(
            method = "submitBlockOutline",
            at = @At(value = "INVOKE", ordinal = 1, target = SUBMIT_HIT_OUTLINE),
            index = 4)
    private int combatated$color(
            PoseStack unusedPose,
            SubmitNodeCollector unusedCollector,
            RenderType unusedType,
            BlockOutlineRenderState state,
            int color,
            float unusedWidth,
            boolean unusedTranslucent) {
        PlacementOutline.Target target = state.getData(PlacementOutline.TARGET);
        return target == null ? color : target.color();
    }

    @ModifyArg(
            method = "submitBlockOutline",
            at = @At(value = "INVOKE", ordinal = 1, target = SUBMIT_HIT_OUTLINE),
            index = 5)
    private float combatated$width(
            PoseStack unusedPose,
            SubmitNodeCollector unusedCollector,
            RenderType unusedType,
            BlockOutlineRenderState state,
            int unusedColor,
            float width,
            boolean unusedTranslucent) {
        return state.getData(PlacementOutline.TARGET) == null ? width : width * PlacementOutline.lineScale;
    }
}
