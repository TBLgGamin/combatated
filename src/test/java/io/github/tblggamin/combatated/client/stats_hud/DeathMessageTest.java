package io.github.tblggamin.combatated.client.stats_hud;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class DeathMessageTest {
    private static final UUID ME = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID ALICE = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    private static final UUID BOB = UUID.fromString("00000000-0000-0000-0000-00000000000c");

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void yourKillCounts() {
        assertTrue(DeathMessage.isKillBy(
                Component.translatable("death.attack.player", player("Alice", ALICE), player("Me", ME)), ME));
    }

    @Test
    void yourKillWithAnItemCounts() {
        assertTrue(DeathMessage.isKillBy(
                Component.translatable(
                        "death.attack.player.item",
                        player("Alice", ALICE),
                        player("Me", ME),
                        Component.literal("Sword")),
                ME));
    }

    @Test
    void aKillByAnAssistCounts() {
        assertTrue(DeathMessage.isKillBy(
                Component.translatable("death.fell.assist", player("Alice", ALICE), player("Me", ME)), ME));
        assertTrue(DeathMessage.isKillBy(
                Component.translatable(
                        "death.fell.assist.item", player("Alice", ALICE), player("Me", ME), Component.literal("Sword")),
                ME));
    }

    @Test
    void someoneElsesKillDoesNotCount() {
        assertFalse(DeathMessage.isKillBy(
                Component.translatable("death.attack.player", player("Alice", ALICE), player("Bob", BOB)), ME));
    }

    @Test
    void yourOwnDeathDoesNotCount() {
        assertFalse(DeathMessage.isKillBy(
                Component.translatable("death.attack.player", player("Me", ME), player("Alice", ALICE)), ME));
    }

    @Test
    void yourOwnDeathWithoutAKillerDoesNotCount() {
        assertFalse(DeathMessage.isKillBy(Component.translatable("death.attack.fall", player("Me", ME)), ME));
    }

    @Test
    void killingAMobDoesNotCount() {
        assertFalse(DeathMessage.isKillBy(
                Component.translatable(
                        "death.attack.player", entity("Zombie", EntityTypes.ZOMBIE, ALICE), player("Me", ME)),
                ME));
    }

    @Test
    void argumentsWithoutAHoverDoNotCount() {
        assertFalse(DeathMessage.isKillBy(Component.translatable("death.attack.player", "Alice", "Me"), ME));
        assertFalse(DeathMessage.isKillBy(
                Component.translatable("death.attack.player", Component.literal("Alice"), Component.literal("Me")),
                ME));
    }

    @Test
    void aMessageThatIsNotADeathDoesNotCount() {
        assertFalse(DeathMessage.isKillBy(
                Component.translatable("chat.type.advancement.task", player("Alice", ALICE), player("Me", ME)), ME));
        assertFalse(DeathMessage.isKillBy(Component.literal("Alice was slain by Me"), ME));
    }

    @Test
    void aWrappedMessageCounts() {
        Component death = Component.translatable("death.attack.player", player("Alice", ALICE), player("Me", ME));

        assertTrue(DeathMessage.isKillBy(Component.literal("[PvP] ").append(death), ME));
        assertTrue(DeathMessage.isKillBy(Component.translatable("chat.type.announcement", "Server", death), ME));
        assertTrue(DeathMessage.isKillBy(
                Component.empty().append(Component.literal("x")).append(death), ME));
    }

    private static MutableComponent player(String name, UUID uuid) {
        return entity(name, EntityTypes.PLAYER, uuid);
    }

    private static MutableComponent entity(String name, EntityType<?> type, UUID uuid) {
        HoverEvent hover =
                new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(type, uuid, Component.literal(name)));
        return Component.literal(name).withStyle(Style.EMPTY.withHoverEvent(hover));
    }
}
