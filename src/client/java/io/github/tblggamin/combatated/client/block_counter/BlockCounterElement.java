package io.github.tblggamin.combatated.client.block_counter;

import io.github.tblggamin.combatated.client.HeldBlock;
import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class BlockCounterElement implements HudElement {
    private final BlockCounter.Options options;
    private final HudPainter painter;
    private static final String SEPARATOR = " / ";

    private final CachedText heldText = new CachedText();
    private final CachedText totalText = new CachedText();
    // The held stack count and the inventory total of that block; held is -1 while nothing is shown.
    private int held = -1;
    private int total;

    BlockCounterElement(BlockCounter.Options options, HudPainter painter) {
        this.options = options;
        this.painter = painter;
    }

    void tick(Minecraft mc) {
        Player player = mc.player;
        InteractionHand hand = player == null || player.hasInfiniteMaterials() ? null : HeldBlock.hand(player);
        if (player == null || hand == null) {
            held = -1;
            return;
        }
        ItemStack heldStack = player.getItemInHand(hand);
        Item item = heldStack.getItem();
        int sum = 0;
        NonNullList<ItemStack> items = player.getInventory().getNonEquipmentItems();
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (stack.is(item)) {
                sum += stack.getCount();
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.is(item)) {
            sum += offhand.getCount();
        }
        total = sum;
        held = heldStack.getCount();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (held < 0 || !mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        // Vanilla's crosshair attack indicator occupies height/2 + 9 .. + 25.
        int y = g.guiHeight() / 2
                + (mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR ? 28 : 12)
                + options.offsetY();
        // Each number gets its own color: the held stack tells when to switch slots, the total when to restock.
        String heldLabel = heldText.get(held, Integer::toString);
        String totalLabel = totalText.get(total, Integer::toString);
        int x = g.guiWidth() / 2
                - (painter.width(heldLabel) + painter.width(SEPARATOR) + painter.width(totalLabel)) / 2;
        painter.text(
                g,
                heldLabel,
                x,
                y,
                painter.theme().lowIsBad(held, options.handWarnCount(), options.handCriticalCount()));
        x += painter.width(heldLabel);
        painter.text(g, SEPARATOR, x, y, painter.theme().text());
        x += painter.width(SEPARATOR);
        painter.text(
                g,
                totalLabel,
                x,
                y,
                painter.theme().lowIsBad(total, options.totalWarnCount(), options.totalCriticalCount()));
    }
}
