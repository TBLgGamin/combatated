package io.github.tblggamin.combatated.client.armor_hud;

import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.HotbarLayout;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import io.github.tblggamin.combatated.client.ui.ItemIcon;
import java.util.function.IntFunction;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.NonNullList;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Draws the worn armor pieces and the arrow count beside the hotbar, in the same fixed order as the inventory. */
final class ArmorHudElement implements HudElement {
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final ArmorHud.Options options;
    private final HudPainter painter;
    private final int pitch;
    private final int stripWidth;
    private final IntFunction<String> format;
    private final CachedText[] labels = new CachedText[SLOTS.length];
    private final CachedText arrowLabel = new CachedText();
    private final CachedText heldLabel = new CachedText();
    private final ItemIcon plainArrow = new ItemIcon(Items.ARROW);
    // Written on the client tick, read when drawing; arrowIcon is the first arrow stack found.
    private int arrowCount;
    private ItemStack arrowIcon = ItemStack.EMPTY;
    private boolean arrowsShown;

    ArmorHudElement(ArmorHud.Options options, HudPainter painter) {
        this.options = options;
        this.painter = painter;
        boolean percent = options.text() == ArmorHud.Text.PERCENT;
        pitch = percent ? 26 : 20;
        stripWidth = 3 * pitch + 16;
        format = percent ? ArmorHudElement::percentLabel : Integer::toString;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = new CachedText();
        }
    }

    /** Durability left as a whole percentage, rounded up so that a piece that is not broken never shows 0. */
    static int percent(int remaining, int max) {
        return (remaining * 100 + max - 1) / max;
    }

    private static String percentLabel(int percent) {
        return percent + "%";
    }

    /** Counts the arrows and looks for a bow or crossbow, so that drawing needs no inventory scan. */
    void tick(Minecraft mc) {
        Player player = mc.player;
        if (player == null) {
            arrowsShown = false;
            return;
        }
        int count = 0;
        ItemStack icon = ItemStack.EMPTY;
        boolean bow = false;
        NonNullList<ItemStack> items = player.getInventory().getNonEquipmentItems();
        int size = items.size();
        for (int slot = 0; slot <= size; slot++) {
            ItemStack stack = slot < size ? items.get(slot) : player.getOffhandItem();
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ItemTags.ARROWS)) {
                count += stack.getCount();
                if (icon.isEmpty()) {
                    icon = stack;
                }
            } else if (stack.is(Items.BOW) || stack.is(Items.CROSSBOW)) {
                bow = true;
            }
        }
        arrowCount = count;
        arrowIcon = icon;
        arrowsShown = count > 0 || bow;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.getCameraEntity() instanceof Player player) || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) {
            return;
        }
        boolean arrows = options.showArrows() && arrowsShown;
        ItemStack held = player.getMainHandItem();
        boolean heldShown = options.showHeldItem() && held.isDamageableItem();
        boolean mainSide = options.side() == ArmorHud.Side.MAIN_HAND;
        boolean right = mainSide == (player.getMainArm() == HumanoidArm.RIGHT);
        // Room for vanilla's hotbar attack indicator or the offhand slot.
        int reserved = mainSide ? (mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR ? 24 : 0) : 29;
        int width = stripWidth + (arrows ? pitch : 0) + (heldShown ? pitch : 0);
        int x0 = HotbarLayout.sideStripX(g.guiWidth() / 2, right, reserved, width) + options.offsetX();
        int y = HotbarLayout.itemY(g.guiHeight()) + options.offsetY();
        // The held item is the inner end of the row (next to the hotbar), the arrow slot the outer end.
        int armorX = x0 + (right ? (heldShown ? pitch : 0) : (arrows ? pitch : 0));
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = player.getItemBySlot(SLOTS[i]);
            if (stack.isEmpty()) {
                continue;
            }
            int x = armorX + i * pitch;
            g.item(stack, x, y);
            g.itemDecorations(mc.font, stack, x, y);
            if (options.text() != ArmorHud.Text.NONE && stack.isDamageableItem()) {
                drawLabel(g, stack, labels[i], x, y);
            }
        }
        if (heldShown) {
            int x = right ? x0 : armorX + SLOTS.length * pitch;
            g.item(held, x, y);
            g.itemDecorations(mc.font, held, x, y);
            if (options.text() != ArmorHud.Text.NONE) {
                drawLabel(g, held, heldLabel, x, y);
            }
        }
        if (arrows) {
            drawArrows(g, right ? armorX + SLOTS.length * pitch : x0, y);
        }
    }

    private void drawArrows(GuiGraphicsExtractor g, int x, int y) {
        g.item(arrowCount > 0 ? arrowIcon : plainArrow.stack(), x, y);
        painter.centered(
                g,
                arrowLabel.get(arrowCount, Integer::toString),
                x + 8,
                y - 10,
                painter.theme().lowIsBad(arrowCount, options.arrowWarnCount(), options.arrowCriticalCount()));
    }

    private void drawLabel(GuiGraphicsExtractor g, ItemStack stack, CachedText label, int x, int y) {
        int max = stack.getMaxDamage();
        int remaining = max - stack.getDamageValue();
        int percent = percent(remaining, max);
        int key = options.text() == ArmorHud.Text.PERCENT ? percent : remaining;
        painter.centered(
                g,
                label.get(key, format),
                x + 8,
                y - 10,
                painter.theme().lowIsBad(percent, options.warnPercent(), options.criticalPercent()));
    }
}
