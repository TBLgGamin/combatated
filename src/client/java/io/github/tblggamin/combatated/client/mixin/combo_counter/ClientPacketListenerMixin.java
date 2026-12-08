package io.github.tblggamin.combatated.client.mixin.combo_counter;

import io.github.tblggamin.combatated.client.combo_counter.ComboCounter;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    // The tail runs once the handler is on the client thread; the head also runs on the network thread.
    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void combatated$countCombo(ClientboundDamageEventPacket packet, CallbackInfo unusedCallback) {
        ComboCounter.onDamage(packet.entityId(), packet.sourceCauseId());
    }
}
