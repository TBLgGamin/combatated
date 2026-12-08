package io.github.tblggamin.combatated.client.mixin.stats_hud;

import io.github.tblggamin.combatated.client.stats_hud.StatsHud;
import net.minecraft.client.multiplayer.ClientPacketListener;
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
}
