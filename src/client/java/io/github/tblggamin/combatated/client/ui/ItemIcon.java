package io.github.tblggamin.combatated.client.ui;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * A fixed item to draw as a HUD icon. The stack is created on first use: features are enabled before item components
 * are bound, and creating an {@link ItemStack} then crashes the game.
 */
public final class ItemIcon {
    private final Item item;
    private @Nullable ItemStack stack;

    public ItemIcon(Item item) {
        this.item = item;
    }

    public ItemStack stack() {
        ItemStack current = stack;
        if (current == null) {
            current = new ItemStack(item);
            stack = current;
        }
        return current;
    }
}
