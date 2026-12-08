package io.github.tblggamin.combatated.client.placement_outline;

import io.github.tblggamin.combatated.client.HeldBlock;
import io.github.tblggamin.combatated.client.mixin.placement_outline.BlockItemInvoker;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/**
 * Gives the block outline of every frame the {@link PlacementOutline.Target} of the held block: whether a right-click
 * on the targeted face would place it, decided by vanilla's own placement rules once per tick and face.
 */
final class TargetResolver implements LevelExtractionEvents.AfterBlockOutlineExtraction {
    private final PlacementOutline.Target allowed;
    private final PlacementOutline.Target blocked;

    private int cachedTick = -1;
    private InteractionHand cachedHand = InteractionHand.MAIN_HAND;
    private Direction cachedFace = Direction.DOWN;
    private BlockPos cachedPos = BlockPos.ZERO;
    private PlacementOutline.Target cachedTarget;

    TargetResolver(int goodColor, int badColor) {
        allowed = new PlacementOutline.Target(goodColor);
        blocked = new PlacementOutline.Target(badColor);
        cachedTarget = blocked;
    }

    @Override
    public void afterBlockOutlineExtraction(LevelExtractionContext ctx, @Nullable HitResult hit) {
        BlockOutlineRenderState outline = ctx.levelState().blockOutlineRenderState;
        Player player = Minecraft.getInstance().player;
        if (outline == null || player == null || player.isSpectator()) {
            return;
        }
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        InteractionHand hand = HeldBlock.hand(player);
        if (hand != null) {
            outline.setData(PlacementOutline.TARGET, target(ctx.level(), player, hand, blockHit));
        }
    }

    private PlacementOutline.Target target(ClientLevel level, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos clicked = hit.getBlockPos();
        Direction face = hit.getDirection();
        if (player.tickCount != cachedTick || hand != cachedHand || face != cachedFace || !clicked.equals(cachedPos)) {
            cachedTarget = resolve(level, player, hand, hit);
            cachedTick = player.tickCount;
            cachedHand = hand;
            cachedFace = face;
            cachedPos = clicked.immutable();
        }
        return cachedTarget;
    }

    /** Follows {@code MultiPlayerGameMode.useItemOn}, {@code ItemStack.useOn} and {@code BlockItem.place}. */
    private PlacementOutline.Target resolve(
            ClientLevel level, Player player, InteractionHand hand, BlockHitResult hit) {
        BlockPos clicked = hit.getBlockPos();
        ItemStack stack = player.getItemInHand(hand);
        // HeldBlock only returns a hand that holds a block item.
        BlockItem item = (BlockItem) stack.getItem();
        if (!mayUse(level, player, stack, item, clicked)) {
            return blocked;
        }
        BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
        if (!context.canPlace()) {
            return blocked;
        }
        BlockPlaceContext placement = item.updatePlacementContext(context);
        if (placement == null || !level.isInValidBounds(placement.getClickedPos())) {
            return blocked;
        }
        BlockState state = ((BlockItemInvoker) item).combatated$getPlacementState(placement);
        return state == null ? blocked : allowed;
    }

    private static boolean mayUse(ClientLevel level, Player player, ItemStack stack, BlockItem item, BlockPos clicked) {
        if (!level.getWorldBorder().isWithinBounds(clicked)) {
            return false;
        }
        if (!player.mayBuild() && !stack.canPlaceOnBlockInAdventureMode(new BlockInWorld(level, clicked, false))) {
            return false;
        }
        return !player.getCooldowns().isOnCooldown(stack) && item.getBlock().isEnabled(level.enabledFeatures());
    }
}
