package io.github.tblggamin.combatated.mixin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class CombatatedMixinPluginTest {
    private static final String PACKAGE = "io.github.tblggamin.combatated.mixin";

    @Test
    void mixinOutsideAFeaturePackageAlwaysApplies() {
        assertEquals(Optional.empty(), CombatatedMixinPlugin.featureOf(PACKAGE, PACKAGE + ".CoreMixin"));
    }

    @Test
    void mixinOfAnUnknownFeatureFailsLoudly() {
        assertThrows(
                IllegalStateException.class,
                () -> CombatatedMixinPlugin.featureOf(PACKAGE, PACKAGE + ".no_such_feature.FooMixin"));
    }
}
