package io.github.tblggamin.combatated.client;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import org.jspecify.annotations.Nullable;

/** The hand a right-click would place a block with. */
public final class HeldBlock {
    private HeldBlock() {}

    public static @Nullable InteractionHand hand(Player player) {
        if (player.getMainHandItem().getItem() instanceof BlockItem) {
            return InteractionHand.MAIN_HAND;
        }
        if (player.getOffhandItem().getItem() instanceof BlockItem) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }
}
