package io.github.tblggamin.combatated.gametest;

import static io.github.tblggamin.combatated.gametest.Steps.attack;
import static io.github.tblggamin.combatated.gametest.Steps.click;
import static io.github.tblggamin.combatated.gametest.Steps.clickButton;
import static io.github.tblggamin.combatated.gametest.Steps.commands;
import static io.github.tblggamin.combatated.gametest.Steps.critical;
import static io.github.tblggamin.combatated.gametest.Steps.gear;
import static io.github.tblggamin.combatated.gametest.Steps.hold;
import static io.github.tblggamin.combatated.gametest.Steps.holdUse;
import static io.github.tblggamin.combatated.gametest.Steps.lookAtPoint;
import static io.github.tblggamin.combatated.gametest.Steps.opponent;
import static io.github.tblggamin.combatated.gametest.Steps.opponentAt;
import static io.github.tblggamin.combatated.gametest.Steps.opponentDoes;
import static io.github.tblggamin.combatated.gametest.Steps.player;
import static io.github.tblggamin.combatated.gametest.Steps.screen;
import static io.github.tblggamin.combatated.gametest.Steps.select;
import static io.github.tblggamin.combatated.gametest.Steps.use;
import static io.github.tblggamin.combatated.gametest.Steps.waitTicks;

import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.tblggamin.combatated.client.CombatatedModMenu;
import java.util.List;
import net.minecraft.client.gui.screens.PauseScreen;

/**
 * Every screenshot, one entry each, shot mid-fight on the Skywars map. To change a picture, change its scene; to add
 * one, add a scene. The player starts at {@link #HOME} facing +z, towards the opponent. Each picture shows one feature:
 * see {@link Scene#name()}.
 */
final class Scenes {
    private static final Spot HOME = Spot.at(0.5, -2.0);
    /** The opponent, close enough to trade hits, looking back at the player. */
    private static final Spot CLOSE = Spot.at(0.5, 0.9).lookingAt(0.5, 1.6, -2.0);
    /**
     * Backwards bridging at the end of a bridge out over the void from the middle island's north edge: sneaking with
     * the heels over the edge, facing the island. Scenes then aim down past the last block at its outer face, where the
     * next block goes.
     */
    private static final Spot BRIDGE_END = Spot.at(0.5, -14.2).looking(0.0F, 70.0F);

    private static final ModMenuApi MOD_MENU = new CombatatedModMenu();

    /** Diamond armor with some wear, a sword, a bow and arrows: what a player brings to a fight. */
    private static final Gear FIGHTER = Gear.of(
            "armor.head", "minecraft:diamond_helmet[damage=150]",
            "armor.chest", "minecraft:diamond_chestplate[damage=420]",
            "armor.legs", "minecraft:diamond_leggings[damage=90]",
            "armor.feet", "minecraft:diamond_boots[damage=380]",
            "hotbar.0", "minecraft:diamond_sword[damage=700]",
            "hotbar.1", "minecraft:bow",
            "hotbar.2", "minecraft:cobblestone 41",
            "hotbar.3", "minecraft:ender_pearl 6",
            "hotbar.4", "minecraft:golden_apple 5",
            "hotbar.8", "minecraft:cooked_beef 32",
            "inventory.0", "minecraft:arrow 23",
            "inventory.1", "minecraft:cobblestone 64",
            "weapon.offhand", "minecraft:shield");

    /** The opponent's kit without a shield, so nothing hides its outline. */
    private static final Gear OPPONENT_NO_SHIELD = Gear.of(
            "armor.head", "minecraft:iron_helmet",
            "armor.chest", "minecraft:iron_chestplate",
            "armor.legs", "minecraft:iron_leggings",
            "armor.feet", "minecraft:iron_boots",
            "weapon.mainhand", "minecraft:iron_sword");

    /** The opponent's kit: iron armor, a sword and a shield in the off hand. */
    private static final Gear OPPONENT_GEAR = Gear.of(
            "armor.head", "minecraft:iron_helmet",
            "armor.chest", "minecraft:iron_chestplate",
            "armor.legs", "minecraft:iron_leggings",
            "armor.feet", "minecraft:iron_boots",
            "weapon.mainhand", "minecraft:iron_sword",
            "weapon.offhand", "minecraft:shield");

    static final List<Scene> ALL = List.of(
            Scene.of(
                    "armor_hud",
                    gear(FIGHTER),
                    opponent(CLOSE, OPPONENT_GEAR),
                    opponentDoes("attack continuous"),
                    player(HOME.lookingAt(0.5, 1.2, 0.9)),
                    waitTicks(12),
                    critical()),
            Scene.of(
                    "shield_indicator-blocking",
                    gear(FIGHTER),
                    opponent(CLOSE, OPPONENT_GEAR),
                    opponentDoes("use continuous"),
                    player(HOME.lookingAt(0.5, 1.1, 0.9)),
                    waitTicks(15),
                    critical()),
            Scene.of(
                    "shield_indicator-hit",
                    gear(FIGHTER),
                    opponent(CLOSE, OPPONENT_GEAR),
                    opponentDoes("attack continuous"),
                    player(HOME.lookingAt(0.5, 1.1, 0.9)),
                    waitTicks(12),
                    critical()),
            Scene.of(
                    "reach_outline",
                    gear(FIGHTER),
                    opponent(Spot.at(0.5, 1.9).lookingAt(0.5, 1.6, -1.2), OPPONENT_NO_SHIELD),
                    opponentDoes("attack continuous"),
                    opponentDoes("move right"),
                    player(Spot.at(0.5, -1.2).lookingAt(0.5, 1.0, 1.9)),
                    waitTicks(4)),
            Scene.of(
                    "combo_counter",
                    gear(FIGHTER),
                    opponent(CLOSE, OPPONENT_GEAR),
                    player(HOME.lookingAt(0.5, 1.3, 0.9)),
                    // Knockback carries the opponent out of reach; putting it back stands in for chasing it.
                    attack(1),
                    opponentAt(CLOSE),
                    attack(1),
                    opponentAt(CLOSE),
                    attack(1),
                    opponentAt(CLOSE),
                    critical()),
            Scene.of("placement_outline-bridging", bridge(), select(2), sneak(), waitTicks(10), aimAtBridgeEnd()),
            Scene.of(
                    "placement_outline-blocked",
                    bridge(),
                    player(BRIDGE_END.looking(0.0F, 70.0F)),
                    select(2),
                    sneak(),
                    waitTicks(10)),
            Scene.of("block_counter", bridge(), select(2), sneak(), waitTicks(10), aimAtBridgeEnd()),
            Scene.of(
                    "cooldown_timers",
                    gear(FIGHTER),
                    player(HOME.looking(180.0F, -18.0F)),
                    select(3),
                    use(),
                    waitTicks(5)),
            Scene.of(
                    "stats_hud",
                    gear(FIGHTER),
                    opponent(CLOSE, OPPONENT_GEAR),
                    opponentDoes("attack continuous"),
                    player(HOME.lookingAt(0.5, 1.3, 0.9)),
                    click(12)),
            Scene.of(
                    "low_shield_fire",
                    gear(FIGHTER),
                    commands(
                            "effect give @s minecraft:fire_resistance infinite 0 true",
                            "setblock ~ ~ ~ minecraft:fire"),
                    opponent(CLOSE, OPPONENT_GEAR),
                    opponentDoes("attack continuous"),
                    player(HOME.lookingAt(0.5, 1.3, 0.9)),
                    holdUse(),
                    waitTicks(20)),
            Scene.of(
                    "menu-screen",
                    screen(() -> MOD_MENU.getModConfigScreenFactory().create(new PauseScreen(true)))),
            Scene.of(
                    "menu-feature",
                    screen(() -> MOD_MENU.getModConfigScreenFactory().create(new PauseScreen(true))),
                    clickButton("HUD"),
                    clickButton("Options...")));

    /** A six-block cobblestone bridge out of the middle island's north edge, with the player at its end. */
    private static Step bridge() {
        return stage -> {
            gear(FIGHTER).run(stage);
            stage.command("fill 0 " + Arena.TOP + " -9 0 " + Arena.TOP + " -14 minecraft:cobblestone");
            player(BRIDGE_END).run(stage);
        };
    }

    /** Aims at the middle of the bridge's outer face, where the next block goes. */
    private static Step aimAtBridgeEnd() {
        return stage -> {
            lookAtPoint(0.5, Arena.TOP + 0.5, -14.0).run(stage);
            stage.waitTicks(3);
        };
    }

    private static Step sneak() {
        return hold(options -> options.keyShift);
    }

    private Scenes() {}
}
