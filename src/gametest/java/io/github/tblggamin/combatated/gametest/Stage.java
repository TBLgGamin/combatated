package io.github.tblggamin.combatated.gametest;

import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.level.ServerPlayer;

/** The client, the world and the player that scenes act on. */
final class Stage {
    /** The bot opponent's name, as Carpet spawns it. */
    static final String OPPONENT = "Opponent";
    /** The y players stand on: one above the top of the Skywars islands, far above the superflat ground. */
    static final int FLOOR_Y = 151;

    private final ClientGameTestContext client;
    private final TestSingleplayerContext world;

    Stage(ClientGameTestContext client, TestSingleplayerContext world) {
        this.client = client;
        this.world = world;
    }

    ClientGameTestContext client() {
        return client;
    }

    TestInput input() {
        return client.getInput();
    }

    /** Runs a command as the player, so {@code @s} and {@code ~} refer to them. */
    void command(String command) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = world.getConnection().getServerPlayer();
            server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), command);
        });
        world.getConnection().waitForClientboundPackets();
    }

    /** Removes advancement and recipe pop-ups, which would cover the HUD. */
    void clearToasts() {
        client.runOnClient(mc -> mc.gui.toastManager().clear());
    }

    /** Runs many commands as the player in one server task, for building. */
    void commands(List<String> commands) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = world.getConnection().getServerPlayer();
            for (String command : commands) {
                server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), command);
            }
        });
        world.getConnection().waitForClientboundPackets();
    }

    void waitTicks(int ticks) {
        client.waitTicks(ticks);
    }

    /** Puts the world back to what every scene starts from: no screen, no held keys, no bot, a bare player. */
    void reset() {
        client.setScreen(() -> null);
        input().releaseKey(options -> options.keyUse);
        input().releaseKey(options -> options.keyUp);
        input().releaseKey(options -> options.keySprint);
        input().releaseKey(options -> options.keyShift);
        command("player " + OPPONENT + " stop");
        command("player " + OPPONENT + " kill");
        command("clear @s");
        command("effect clear @s");
        command("effect give @s minecraft:resistance infinite 4 true");
        command("effect give @s minecraft:saturation infinite 0 true");
        command("fill -5 " + FLOOR_Y + " -5 5 " + FLOOR_Y + " 5 minecraft:air replace minecraft:fire");
        command("tp @s 0.5 " + FLOOR_Y + " -2.5 0 0");
        // Standing in water for a moment puts out a burning player.
        command("setblock ~ ~ ~ minecraft:water");
        waitTicks(3);
        command("setblock ~ ~ ~ minecraft:air");
        input().pressKey(options -> options.keyHotbarSlots[0]);
        waitTicks(10);
    }
}
