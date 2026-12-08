package io.github.tblggamin.combatated.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The building blocks of scenes. Every scene starts from {@link Stage#reset()}. */
final class Steps {
    private static final int GLFW_KEY_ENTER = 257;
    private static final int SPAWN_PROTECTION_TICKS = 60;
    // A full attack recharges in about 12 ticks and a hit entity is immune for 10: a slower beat lands every hit.
    private static final int TICKS_BETWEEN_HITS = 13;

    private Steps() {}

    /** Commands run as the player, without the leading slash. */
    static Step commands(String... commands) {
        return stage -> {
            for (String command : commands) {
                stage.command(command);
            }
        };
    }

    /** Moves the player to a spot on the arena floor. */
    static Step player(Spot spot) {
        return stage -> stage.command(String.format(
                Locale.ROOT,
                "tp @s %.2f %d %.2f %.1f %.1f",
                spot.x(),
                Stage.FLOOR_Y,
                spot.z(),
                spot.yaw(),
                spot.pitch()));
    }

    /** Gives the player items by slot. */
    static Step gear(Gear gear) {
        return stage -> equip(stage, "@s", gear);
    }

    /** Spawns the bot opponent at a spot, in survival, with gear; it shrugs off hits so scenes can hit it. */
    static Step opponent(Spot spot, Gear gear) {
        return stage -> {
            stage.command(String.format(
                    Locale.ROOT,
                    "player %s spawn at %.2f %d %.2f facing %.1f %.1f in minecraft:overworld in survival",
                    Stage.OPPONENT,
                    spot.x(),
                    Stage.FLOOR_Y,
                    spot.z(),
                    spot.yaw(),
                    spot.pitch()));
            stage.waitTicks(10);
            equip(stage, Stage.OPPONENT, gear);
            stage.command("effect give " + Stage.OPPONENT + " minecraft:resistance infinite 3 true");
            stage.command("effect give " + Stage.OPPONENT + " minecraft:regeneration infinite 4 true");
            // A freshly spawned player can't be hurt for its first 60 ticks.
            stage.waitTicks(SPAWN_PROTECTION_TICKS);
        };
    }

    /** Puts the opponent back at a spot, such as after knockback carried it out of reach between hits. */
    static Step opponentAt(Spot spot) {
        return stage -> stage.command(String.format(
                Locale.ROOT,
                "tp %s %.2f %d %.2f %.1f %.1f",
                Stage.OPPONENT,
                spot.x(),
                Stage.FLOOR_Y,
                spot.z(),
                spot.yaw(),
                spot.pitch()));
    }

    /** A Carpet action for the bot, such as {@code use continuous} or {@code stop}. */
    static Step opponentDoes(String action) {
        return stage -> stage.command("player " + Stage.OPPONENT + " " + action);
    }

    /** Selects a hotbar slot (0 to 8). */
    static Step select(int slot) {
        return stage -> stage.input().pressKey(options -> options.keyHotbarSlots[slot]);
    }

    /** Turns the player's view to a point in the world, measured from where its eyes really are. */
    static Step lookAtPoint(double x, double y, double z) {
        return stage -> {
            float[] angles = stage.client().computeOnClient(mc -> {
                Vec3 eye = Objects.requireNonNull(mc.player).getEyePosition();
                double dx = x - eye.x;
                double dy = y - eye.y;
                double dz = z - eye.z;
                float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
                return new float[] {yaw, pitch};
            });
            stage.input().lookAt(angles[0], angles[1]);
        };
    }

    /** Turns the player's view. */
    static Step look(float yaw, float pitch) {
        return stage -> stage.input().lookAt(yaw, pitch);
    }

    /** Left-clicks {@code times} times, slow enough that every hit on an entity lands. */
    static Step attack(int times) {
        return stage -> {
            for (int i = 0; i < times; i++) {
                leftClick(stage);
                stage.waitTicks(TICKS_BETWEEN_HITS);
            }
        };
    }

    /** Left-clicks {@code times} times quickly, for the clicks per second counter. */
    static Step click(int times) {
        return stage -> {
            for (int i = 0; i < times; i++) {
                leftClick(stage);
                stage.waitTicks(2);
            }
        };
    }

    /** Presses use once, such as to throw an ender pearl. */
    static Step use() {
        return stage -> stage.input().pressKey(options -> options.keyUse);
    }

    /** Holds a key until the scene ends, such as forward, sprint or sneak. */
    static Step hold(Function<Options, KeyMapping> key) {
        return stage -> stage.input().holdKey(key);
    }

    /** Jumps once. */
    static Step jump() {
        return stage -> stage.input().pressKey(options -> options.keyJump);
    }

    /** Holds use until the scene ends, such as to raise a shield. */
    static Step holdUse() {
        return stage -> stage.input().holdKey(options -> options.keyUse);
    }

    static Step waitTicks(int ticks) {
        return stage -> stage.waitTicks(ticks);
    }

    /** Opens a screen. */
    static Step screen(Supplier<@Nullable Screen> screen) {
        return stage -> {
            stage.client().setScreen(screen);
            stage.waitTicks(5);
            moveCursorAway(stage);
        };
    }

    /**
     * Presses the button with this label on the open screen, also inside option lists (the test API only finds
     * top-level buttons).
     */
    static Step clickButton(String label) {
        return stage -> {
            stage.client().runOnClient(mc -> {
                Screen screen = mc.gui.screen();
                AbstractButton button = screen == null ? null : find(screen.children(), label);
                if (button == null) {
                    throw new IllegalStateException("No button '" + label + "' on " + screen);
                }
                button.onPress(new KeyEvent(GLFW_KEY_ENTER, 0, 0));
            });
            stage.waitTicks(5);
            moveCursorAway(stage);
        };
    }

    // A cursor over a button shows its tooltip over the screen.
    private static void moveCursorAway(Stage stage) {
        stage.input().setCursorPos(0.0, 0.0);
        stage.waitTicks(2);
    }

    private static @Nullable AbstractButton find(List<? extends GuiEventListener> children, String label) {
        for (GuiEventListener child : children) {
            if (child instanceof AbstractButton button
                    && button.getMessage().getString().equals(label)) {
                return button;
            }
            if (child instanceof ContainerEventHandler container) {
                AbstractButton found = find(container.children(), label);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // A simulated mouse press only grabs the mouse while the game window has no focus, so the click goes straight to
    // the key bound to attack, the way a real click does once the mouse is grabbed.
    private static void leftClick(Stage stage) {
        stage.client().runOnClient(mc -> KeyMapping.click(InputConstants.getKey(mc.options.keyAttack.saveString())));
    }

    /** Jumps, then left-clicks while falling: a critical hit, with its particles. */
    static Step critical() {
        return stage -> {
            stage.input().pressKey(options -> options.keyJump);
            stage.waitTicks(6);
            leftClick(stage);
            stage.waitTicks(2);
        };
    }

    private static void equip(Stage stage, String target, Gear gear) {
        for (Map.Entry<String, String> item : gear.items().entrySet()) {
            stage.command("item replace entity " + target + " " + item.getKey() + " with " + item.getValue());
        }
    }
}
