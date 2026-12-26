package dev.aicheatclient.hud;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.aicheatclient.input.ModuleRuntime;
import dev.aicheatclient.gui.HudEditorScreen;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class HudCommands {
    private HudCommands() { }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> hud = literal("aichud");
            hud.then(literal("edit").executes(context -> {
                MinecraftClient.getInstance().setScreen(new HudEditorScreen());
                return 1;
            }));

            hud.then(literal("list").executes(context -> {
                context.getSource().sendFeedback(Text.literal(
                        "HUDs: watermark, coordinates, fps, targethud, cps, keystrokes, speedometer, armorhud, potionhud, totemcounter, cooldownhud, idle."));
                context.getSource().sendFeedback(Text.literal(
                        "Edit visually with /aichud edit; move with /aichud move <id> <x> <y>; reset all with /aichud reset all."));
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
                                                if (HudLayout.move(id, x, y)) {
                                                    context.getSource().sendFeedback(Text.literal(
                                                            "Moved " + id + " to " + x + ", " + y + "."));
                                                } else {
                                                    context.getSource().sendFeedback(Text.literal(
                                                            "Unknown HUD id. Check /aichud list."));
                                                }
                                                return 1;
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
                        return 1;
                    })));

            hud.then(literal("toggle")
                    .then(argument("id", StringArgumentType.word()).executes(context -> {
                        String id = StringArgumentType.getString(context, "id");
                        Module module = ModuleManager.get(id);
                        if (module == null || !module.isImplemented()) {
                            context.getSource().sendFeedback(Text.literal(
                                    "That module is not implemented in this build."));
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
                            context.getSource().sendFeedback(Text.literal(
                                    "Modes: clear, rain, storm, snow."));
                            return 0;
                        }
                        context.getSource().sendFeedback(Text.literal(
                                "Ambience mode: " + mode + ". Toggle Ambience to apply it."));
                        return 1;
                    })));

            dispatcher.register(hud);
            dispatcher.register(alias("event", "event"));
            dispatcher.register(alias("ah", "ah"));
            dispatcher.register(alias("daily", "daily"));
            dispatcher.register(alias("bp", "bp"));
            dispatcher.register(alias("buyer", "buyer"));
            dispatcher.register(alias("mineskills", "mineskills"));
            dispatcher.register(alias("ps", "ps"));
            dispatcher.register(literal("warp")
                    .executes(context -> sendHolyWorld(context, "warp"))
                    .then(argument("destination", StringArgumentType.greedyString())
                            .executes(context -> sendHolyWorld(context,
                                    "warp " + StringArgumentType.getString(context, "destination")))));
        });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> alias(String name, String command) {
        return literal(name).executes(context -> sendHolyWorld(context, command))
                .then(argument("args", StringArgumentType.greedyString())
                        .executes(context -> sendHolyWorld(context,
                                command + " " + StringArgumentType.getString(context, "args"))));
    }

    private static int sendHolyWorld(CommandContext<FabricClientCommandSource> context, String command) {
        Module helper = ModuleManager.get("holyworldhelper");
        if (helper == null || !helper.isEnabled()) {
            context.getSource().sendFeedback(Text.literal(
                    "Enable HolyWorldHelper in the Misc tab first."));
            return 0;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            context.getSource().sendFeedback(Text.literal("Join a server first."));
            return 0;
        }
        client.player.sendChatMessage("/" + command, null);
        context.getSource().sendFeedback(Text.literal("Sent /" + command));
        return 1;
    }
}
