package io.github.tblggamin.combatated.client.stats_hud;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.HoverEvent.EntityTooltipInfo;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.EntityTypes;
import org.jspecify.annotations.Nullable;

/**
 * Reads the server's death messages. Vanilla puts the victim first and the killer after it, each as a name with a
 * show-entity hover that carries the entity's type and UUID.
 */
final class DeathMessage {
    private static final String KEY_PREFIX = "death.";

    private DeathMessage() {}

    /** Whether {@code message}, or a message it wraps, reports another player dying to {@code self}. */
    static boolean isKillBy(Component message, UUID self) {
        if (message.getContents() instanceof TranslatableContents translatable) {
            Object[] args = translatable.getArgs();
            if (translatable.getKey().startsWith(KEY_PREFIX)) {
                return isKillBy(args, self);
            }
            for (Object arg : args) {
                if (arg instanceof Component component && isKillBy(component, self)) {
                    return true;
                }
            }
        }
        for (Component sibling : message.getSiblings()) {
            if (isKillBy(sibling, self)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isKillBy(Object[] args, UUID self) {
        if (args.length < 2) {
            return false;
        }
        EntityTooltipInfo victim = entity(args[0]);
        if (victim == null || !victim.type.equals(EntityTypes.PLAYER) || victim.uuid.equals(self)) {
            return false;
        }
        for (int i = 1; i < args.length; i++) {
            EntityTooltipInfo killer = entity(args[i]);
            if (killer != null && killer.uuid.equals(self)) {
                return true;
            }
        }
        return false;
    }

    // Plain string arguments carry no hover.
    private static @Nullable EntityTooltipInfo entity(Object arg) {
        if (arg instanceof Component component
                && component.getStyle().getHoverEvent() instanceof HoverEvent.ShowEntity show) {
            return show.entity();
        }
        return null;
    }
}
