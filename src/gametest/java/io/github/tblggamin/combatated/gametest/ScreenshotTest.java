package io.github.tblggamin.combatated.gametest;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/**
 * Shoots the screenshots of {@link Scenes} on the {@link Arena} Skywars map, in survival. The {@code screenshots}
 * Gradle task starts one client per scene group, with only that group's feature enabled, and passes the group in the
 * {@code combatated.group} system property; {@code -Pscenes=a,b} narrows it to scenes or groups by name. The PNGs go to
 * the directory in the {@code combatated.screenshots} system property.
 */
public final class ScreenshotTest implements FabricClientGameTest {
    private static final int WIDTH = 1920;
    private static final int HEIGHT = 1080;
    private static final int GUI_SCALE = 3;
    // Far enough to see the ring of islands, too short to see the superflat ground far below.
    private static final int RENDER_DISTANCE = 8;

    @Override
    public void runTest(ClientGameTestContext client) {
        Set<String> wanted = Arrays.stream(
                        System.getProperty("combatated.scenes", "").split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toSet());
        Path destination = Path.of(System.getProperty("combatated.screenshots", "screenshots"));
        String group = System.getProperty("combatated.group", "");
        client.getInput().resizeWindow(WIDTH, HEIGHT);
        client.runOnClient(mc -> {
            mc.options.guiScale().set(GUI_SCALE);
            mc.options.chatVisibility().set(ChatVisiblity.HIDDEN);
        });
        try (TestSingleplayerContext world = client.worldBuilder()
                .adjustSettings(ScreenshotTest::superflatSurvival)
                .create()) {
            world.getConnection().waitForChunksRender();
            client.runOnClient(mc -> mc.options.renderDistance().set(RENDER_DISTANCE));
            Stage stage = new Stage(client, world);
            Arena.build(stage);
            for (Scene scene : Scenes.ALL) {
                if (!selected(scene, group, wanted)) {
                    continue;
                }
                stage.reset();
                for (Step step : scene.steps()) {
                    step.run(stage);
                }
                stage.clearToasts();
                client.waitTick();
                client.takeScreenshot(TestScreenshotOptions.of(scene.name())
                        .disableCounterPrefix()
                        .withDestinationDir(destination));
            }
        }
    }

    /** Whether this run shoots the scene: its group is the run's group, and {@code -Pscenes} names it or its group. */
    private static boolean selected(Scene scene, String group, Set<String> wanted) {
        boolean inGroup = group.isEmpty() || group.equals(scene.group());
        boolean named = wanted.isEmpty() || wanted.contains(scene.name()) || wanted.contains(scene.group());
        return inGroup && named;
    }

    private static void superflatSurvival(WorldCreationUiState settings) {
        settings.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL);
        settings.setDifficulty(Difficulty.PEACEFUL);
        settings.setAllowCommands(true);
        settings.setGenerateStructures(false);
        settings.getNormalPresetList().stream()
                .filter(type -> type.preset() != null && type.preset().is(WorldPresets.FLAT))
                .findFirst()
                .ifPresent(settings::setWorldType);
    }
}
