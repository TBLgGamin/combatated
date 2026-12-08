package io.github.tblggamin.combatated.client.mixin.stats_hud;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.tblggamin.combatated.client.stats_hud.StatsHud;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {
    @Inject(method = "click", at = @At("HEAD"))
    private static void combatated$countClick(InputConstants.Key key, CallbackInfo unusedCallback) {
        StatsHud.onKeyClick(key);
    }
}
