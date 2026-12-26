package dev.aicheatclient.mixin;

import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void aicheatclient$hideVanillaCrosshair(MatrixStack matrices, CallbackInfo callback) {
        Module crosshair = ModuleManager.get("customcrosshair");
        if (crosshair != null && crosshair.isEnabled()) callback.cancel();
    }
}
