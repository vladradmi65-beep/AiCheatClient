package dev.aicheatclient.mixin;

import dev.aicheatclient.input.DotCommandHandler;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    private void aicheatclient$handleDotCommand(String chatText, boolean addToHistory, CallbackInfo ci) {
        if (DotCommandHandler.handle(chatText)) ci.cancel();
    }
}
