package dev.aicheatclient.hud;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.aicheatclient.gui.HudEditorScreen;
import dev.aicheatclient.input.ModuleRuntime;
import dev.aicheatclient.input.ConfigProfiles;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class HudCommands {
    private static volatile boolean openEditorNextTick;

    private HudCommands() { }

    public static void openEditor() { openEditorNextTick = true; }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openEditorNextTick) {
                openEditorNextTick = false;
                client.setScreen(new HudEditorScreen());
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> hud = literal("aichud");
            hud.then(literal("edit").executes(context -> {
                openEditorNextTick = true;
                return 1;
            }));
            hud.then(literal("list").executes(context -> {
                context.getSource().sendFeedback(Text.literal(
                        "Visual HUDs: watermark, coordinates, directionhud, biomehud, worldtimehud, pinghud, fps, targethud, cps, keystrokes, speedometer, armorhud, potionhud, totemcounter, cooldownhud."));
                context.getSource().sendFeedback(Text.literal(
                        "Use .aichud edit to drag HUDs; .aichud reset all restores positions."));
                return 1;
            }));
            hud.then(literal("move")
                    .then(argument("id", StringArgumentType.word())
                            .then(argument("x", IntegerArgumentType.integer(0, 5000))
                                    .then(argument("y", IntegerArgumentType.integer(0, 5000))
                                            .executes(context -> {
                                                String id = StringArgumentType.getString(context, "id");
                                                int x = IntegerArgumentType.getInteger(context, "x");
                                                int y = IntegerArgumentType.getInteger(context, "y");
                                                boolean moved = HudLayout.move(id, x, y);
                                                context.getSource().sendFeedback(Text.literal(moved
                                                        ? "Moved " + id + " to " + x + ", " + y + "."
                                                        : "Unknown visual HUD id."));
                                                return moved ? 1 : 0;
                                            })))));
            hud.then(literal("reset")
                    .then(literal("all").executes(context -> {
                        HudLayout.resetAll();
                        context.getSource().sendFeedback(Text.literal("Reset all HUD positions."));
                        return 1;
                    }))
                    .then(argument("id", StringArgumentType.word()).executes(context -> {
                        String id = StringArgumentType.getString(context, "id");
                        boolean reset = HudLayout.reset(id);
                        context.getSource().sendFeedback(Text.literal(reset
                                ? "Reset HUD position: " + id : "Unknown HUD id."));
                        return reset ? 1 : 0;
                    })));
            hud.then(literal("toggle")
                    .then(argument("id", StringArgumentType.word()).executes(context -> {
                        String id = StringArgumentType.getString(context, "id");
                        Module module = ModuleManager.get(id);
                        if (module == null || !module.isImplemented()) {
                            context.getSource().sendFeedback(Text.literal("Unknown visual module."));
                            return 0;
                        }
                        module.toggle();
                        context.getSource().sendFeedback(Text.literal(
                                module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF")));
                        return 1;
                    })));
            hud.then(literal("ambience")
                    .then(argument("mode", StringArgumentType.word()).executes(context -> {
                        String mode = StringArgumentType.getString(context, "mode").toLowerCase();
                        if (!ModuleRuntime.setAmbienceMode(mode)) {
                            context.getSource().sendFeedback(Text.literal("Modes: clear, rain, storm, snow."));
                            return 0;
                        }
                        context.getSource().sendFeedback(Text.literal(
                                "Ambience mode: " + mode + ". Enable Ambience to apply it."));
                        return 1;
                    })));
            dispatcher.register(hud);

            LiteralArgumentBuilder<FabricClientCommandSource> config = literal("aicconfig");
            config.then(literal("save").then(argument("name", StringArgumentType.word()).executes(context -> {
                String name = StringArgumentType.getString(context, "name");
                boolean saved = ConfigProfiles.save(name);
                context.getSource().sendFeedback(Text.literal(saved
                        ? "Saved profile: " + name : "Invalid name or could not save profile. Use 1-24 letters, numbers, _ or -."));
                return saved ? 1 : 0;
            })));
            config.then(literal("load").then(argument("name", StringArgumentType.word()).executes(context -> {
                String name = StringArgumentType.getString(context, "name");
                boolean loaded = ConfigProfiles.load(name);
                context.getSource().sendFeedback(Text.literal(loaded
                        ? "Loaded profile: " + name : "Profile not found or could not be loaded."));
                return loaded ? 1 : 0;
            })));
            config.then(literal("delete").then(argument("name", StringArgumentType.word()).executes(context -> {
                String name = StringArgumentType.getString(context, "name");
                boolean deleted = ConfigProfiles.delete(name);
                context.getSource().sendFeedback(Text.literal(deleted
                        ? "Deleted profile: " + name : "Profile not found or could not be deleted."));
                return deleted ? 1 : 0;
            })));
            config.then(literal("list").executes(context -> {
                java.util.List<String> profiles = ConfigProfiles.list();
                context.getSource().sendFeedback(Text.literal(profiles.isEmpty()
                        ? "No saved profiles." : "Profiles: " + String.join(", ", profiles)));
                return 1;
            }));
            dispatcher.register(config);

        });
    }
}
