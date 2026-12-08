package io.github.tblggamin.combatated.gametest;

/** One thing that happens while a scene is set up. Build steps with {@link Steps}. */
@FunctionalInterface
interface Step {
    void run(Stage stage);
}
