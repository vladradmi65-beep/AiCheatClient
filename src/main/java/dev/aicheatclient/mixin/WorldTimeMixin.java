package dev.aicheatclient.mixin;

import dev.aicheatclient.input.ModuleRuntime;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies the ambience clock only to the local client world. */
@Mixin(World.class)
public abstract class WorldTimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("RETURN"), cancellable = true)
    private void aicheatclient$overrideVisualTime(CallbackInfoReturnable<Long> cir) {
        if ((Object) this instanceof ClientWorld) {
            long override = ModuleRuntime.getVisualTimeOverride();
            if (override >= 0L) cir.setReturnValue(override);
        }
    }
}
