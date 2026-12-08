package io.github.tblggamin.combatated.client.mixin.stats_hud;

import io.github.tblggamin.combatated.client.stats_hud.StatsHud;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handlePongResponse", at = @At("HEAD"))
    private void combatated$measurePing(ClientboundPongResponsePacket packet, CallbackInfo unusedCallback) {
        StatsHud.onPong(packet.time());
    }

    // The tail runs once the handler is on the client thread; the head also runs on the network thread.
    @Inject(method = "handlePlayerCombatKill", at = @At("TAIL"))
    private void combatated$countDeath(ClientboundPlayerCombatKillPacket packet, CallbackInfo unusedCallback) {
        StatsHud.onPlayerKilled(packet.playerId());
    }
}
