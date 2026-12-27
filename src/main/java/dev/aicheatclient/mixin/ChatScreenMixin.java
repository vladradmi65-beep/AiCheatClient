package dev.aicheatclient.mixin;

import dev.aicheatclient.input.DotCommandHandler;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    private void aicheatclient$handleDotCommand(String chatText, boolean addToHistory,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (DotCommandHandler.handle(chatText)) {
            cir.setReturnValue(true);
        }
    }
}
