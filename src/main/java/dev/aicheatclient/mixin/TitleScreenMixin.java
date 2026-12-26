package dev.aicheatclient.mixin;

import dev.aicheatclient.gui.MainMenuScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Shadow
    protected abstract <T extends Element & Drawable & Selectable> T addDrawableChild(T drawableElement);

    @Inject(method = "init", at = @At("TAIL"))
    private void aicheatclient$addCustomMenuButton(CallbackInfo ci) {
        TitleScreen screen = (TitleScreen) (Object) this;
        int x = Math.max(6, screen.width - 112);
        int y = Math.max(6, screen.height - 28);
        this.addDrawableChild(new ButtonWidget(x, y, 106, 20, Text.literal("AiCheatClient"),
                button -> MinecraftClient.getInstance().setScreen(new MainMenuScreen(screen))));
    }
}
