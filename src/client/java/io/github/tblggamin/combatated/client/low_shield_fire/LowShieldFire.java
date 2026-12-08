package io.github.tblggamin.combatated.client.low_shield_fire;

import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Lowers the first-person shield and the burning overlay so they cover less of the screen. */
public final class LowShieldFire implements Feature<LowShieldFire.Options> {
    /**
     * Options of the low shield and fire.
     *
     * @param shieldOffset how far the first-person shield moves down; 0 keeps vanilla
     * @param fireOffset how far the burning overlay moves down; 0 keeps vanilla
     */
    public record Options(float shieldOffset, float fireOffset) {}

    public static final Option.FloatRange SHIELD_OFFSET =
            FeatureOptions.floatRange("shieldOffset", 0.0F, 1.0F, 0.05F, 0.2F);
    public static final Option.FloatRange FIRE_OFFSET =
            FeatureOptions.floatRange("fireOffset", 0.0F, 1.0F, 0.05F, 0.3F);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(
            values -> new Options(values.get(SHIELD_OFFSET), values.get(FIRE_OFFSET)), SHIELD_OFFSET, FIRE_OFFSET);

    private static float shieldOffset;
    private static float fireOffset;

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.LOW_SHIELD_FIRE;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        shieldOffset = options.shieldOffset();
        fireOffset = options.fireOffset();
    }

    /** Downward offset for a first-person item: non-zero only for shields. */
    public static float shieldOffset(ItemStack stack) {
        return stack.has(DataComponents.BLOCKS_ATTACKS) ? shieldOffset : 0.0F;
    }

    public static float fireOffset() {
        return fireOffset;
    }
}
