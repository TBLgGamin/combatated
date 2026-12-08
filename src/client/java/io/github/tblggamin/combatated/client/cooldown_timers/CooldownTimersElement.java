package io.github.tblggamin.combatated.client.cooldown_timers;

import io.github.tblggamin.combatated.client.mixin.cooldown_timers.CooldownInstanceAccessor;
import io.github.tblggamin.combatated.client.mixin.cooldown_timers.ItemCooldownsAccessor;
import io.github.tblggamin.combatated.client.ui.CachedText;
import io.github.tblggamin.combatated.client.ui.HotbarLayout;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;

/** Draws the remaining cooldown over each hotbar and offhand item that has one. */
final class CooldownTimersElement implements HudElement {
    /** Nine hotbar slots and the offhand. */
    private static final int OFFHAND = 9;

    private final float decimalsBelow;
    private final HudPainter painter;
    private final CachedText[] texts = new CachedText[OFFHAND + 1];

    CooldownTimersElement(CooldownTimers.Options options, HudPainter painter) {
        this.decimalsBelow = options.decimalsBelow();
        this.painter = painter;
        for (int i = 0; i < texts.length; i++) {
            texts[i] = new CachedText();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, DeltaTracker delta) {
        if (!(Minecraft.getInstance().getCameraEntity() instanceof Player player)) {
            return;
        }
        ItemCooldowns cooldowns = player.getCooldowns();
        ItemCooldownsAccessor accessor = (ItemCooldownsAccessor) cooldowns;
        Map<Identifier, ?> map = accessor.combatated$cooldowns();
        if (map.isEmpty()) {
            return;
        }
        float now = accessor.combatated$tickCount() + delta.getGameTimeDeltaPartialTick(true);
        int center = g.guiWidth() / 2;
        int y = HotbarLayout.itemY(g.guiHeight());
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < OFFHAND; slot++) {
            int x = HotbarLayout.slotX(center, slot);
            draw(g, cooldowns, map, now, texts[slot], inventory.getItem(slot), x, y);
        }
        int offhandX = HotbarLayout.offhandX(center, player.getMainArm() == HumanoidArm.RIGHT);
        draw(g, cooldowns, map, now, texts[OFFHAND], player.getOffhandItem(), offhandX, y);
    }

    private void draw(
            GuiGraphicsExtractor g,
            ItemCooldowns cooldowns,
            Map<Identifier, ?> map,
            float now,
            CachedText cached,
            ItemStack stack,
            int x,
            int y) {
        if (stack.isEmpty()) {
            return;
        }
        Object instance = map.get(cooldowns.getCooldownGroup(stack));
        if (instance == null) {
            return;
        }
        float remaining = ((CooldownInstanceAccessor) instance).combatated$endTime() - now;
        if (remaining <= 0.0F) {
            return;
        }
        painter.centered(
                g,
                cached.get(CooldownText.key(remaining, decimalsBelow), CooldownText::text),
                x + 8,
                y + 4,
                painter.theme().warning());
    }
}
