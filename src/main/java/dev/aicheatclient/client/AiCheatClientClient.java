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
import dev.aicheatclient.render.TargetESP;
import dev.aicheatclient.render.TargetTracker;
import dev.aicheatclient.render.PlayerCosmetics;
import dev.aicheatclient.render.NameTagsModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class AiCheatClientClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.initialize();
        ModuleBindConfig.load();
        ModuleSettingsConfig.load();
        ModuleStateConfig.load();
        HudLayout.load();
        ClientTickEvents.END_CLIENT_TICK.register(ModuleManager::tick);
        HudRenderer.register();
        SnowAmbience.register();
        TargetTracker.register();
        TargetESP.register();
        NameTagsModule.register();
        PlayerCosmetics.register();
        HudCommands.register();
        ClientKeybinds.register();
    }
}
