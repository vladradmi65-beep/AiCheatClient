package dev.aicheatclient.mixin;

import dev.aicheatclient.render.SoundESP;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures positional sound packets for the optional client-side sound visualizer. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class SoundPacketMixin {
    @Inject(method = "onPlaySound", at = @At("HEAD"))
    private void aicheatclient$captureSound(PlaySoundS2CPacket packet, CallbackInfo ci) {
        SoundESP.onSoundPacket(packet);
    }
}
