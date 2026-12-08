package io.github.tblggamin.combatated.mixin;

import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Skips the mixins of disabled features, so a disabled feature costs nothing at runtime.
 *
 * <p>A mixin belongs to the feature named by its first subpackage: {@code <mixin package>.<feature id>.FooMixin}.
 * Mixins directly in the mixin package always apply. Used by both the common and the client mixin config.
 */
public final class CombatatedMixinPlugin implements IMixinConfigPlugin {
    private String mixinPackage = "";

    @Override
    public void onLoad(String mixinPackage) {
        this.mixinPackage = mixinPackage;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return featureOf(mixinPackage, mixinClassName)
                .map(FeatureToggles.global()::isEnabled)
                .orElse(true);
    }

    static Optional<FeatureInfo> featureOf(String mixinPackage, String mixinClassName) {
        String relative = mixinClassName.substring(mixinPackage.length() + 1);
        int dot = relative.indexOf('.');
        if (dot < 0) {
            return Optional.empty();
        }
        String id = relative.substring(0, dot);
        return Optional.of(FeatureCatalog.byId(id)
                .orElseThrow(() -> new IllegalStateException(
                        "Mixin " + mixinClassName + " is in the package of unknown feature " + id)));
    }

    @Override
    public @Nullable String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public @Nullable List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
