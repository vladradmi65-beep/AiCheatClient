package dev.aicheatclient.client;

import dev.aicheatclient.hud.HudCommands;
import dev.aicheatclient.hud.HudLayout;
import dev.aicheatclient.hud.HudRenderer;
import dev.aicheatclient.input.ClientKeybinds;
import dev.aicheatclient.input.ModuleBindConfig;
import dev.aicheatclient.input.ModuleSettingsConfig;
import dev.aicheatclient.input.ModuleStateConfig;
import dev.aicheatclient.module.ModuleManager;
import dev.aicheatclient.render.SnowAmbience;
import dev.aicheatclient.render.EntityESP;
import dev.aicheatclient.render.ItemESP;
import dev.aicheatclient.render.NameTags;
import dev.aicheatclient.render.SoundESP;
import dev.aicheatclient.render.ShaderESP;
import dev.aicheatclient.render.TargetESP;
import net.fabricmc.api.ClientModInitializer;

public final class AiCheatClientClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.initialize();
        TargetESP.register();
        EntityESP.register();
        ItemESP.register();
        NameTags.register();
        SoundESP.register();
        ShaderESP.register();
        ModuleBindConfig.load();
        ModuleSettingsConfig.load();
        ModuleStateConfig.load();
        HudLayout.load();
        HudRenderer.register();
        SnowAmbience.register();
        HudCommands.register();
        ClientKeybinds.register();
    }
}
