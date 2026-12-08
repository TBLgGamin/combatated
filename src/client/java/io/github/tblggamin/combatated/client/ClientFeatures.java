package io.github.tblggamin.combatated.client;

import io.github.tblggamin.combatated.client.armor_hud.ArmorHud;
import io.github.tblggamin.combatated.client.block_counter.BlockCounter;
import io.github.tblggamin.combatated.client.combo_counter.ComboCounter;
import io.github.tblggamin.combatated.client.cooldown_timers.CooldownTimers;
import io.github.tblggamin.combatated.client.low_shield_fire.LowShieldFire;
import io.github.tblggamin.combatated.client.placement_outline.PlacementOutline;
import io.github.tblggamin.combatated.client.reach_outline.ReachOutline;
import io.github.tblggamin.combatated.client.shield_indicator.ShieldIndicator;
import io.github.tblggamin.combatated.client.stats_hud.StatsHud;
import io.github.tblggamin.combatated.client.ui.HudPainter;
import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.Feature;
import java.util.List;

/** Features that only run on the client: HUD, rendering, input. */
final class ClientFeatures {
    private ClientFeatures() {}

    static List<Feature<?>> all(Theme theme) {
        HudPainter painter = new HudPainter(theme);
        return List.of(
                new ArmorHud(painter),
                new ShieldIndicator(theme),
                new PlacementOutline(theme),
                new CooldownTimers(painter),
                new BlockCounter(painter),
                new ComboCounter(painter),
                new StatsHud(painter),
                new LowShieldFire(),
                new ReachOutline(theme));
    }
}
