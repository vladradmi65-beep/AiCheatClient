package dev.aicheatclient.hud;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.aicheatclient.input.ModuleRuntime;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class HudCommands {
    private HudCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("aichud")
                        .then(literal("list").executes(context -> {
                            context.getSource().sendFeedback(Text.literal(
                                    "HUDs: watermark, coordinates, fps. Use /aichud move <id> <x> <y>."));
                            return 1;
                        }))
                        .then(literal("move")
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
                                                                        "Unknown HUD id. Use watermark, coordinates or fps."));
                                                            }
                                                            return 1;
                                                        }))))))
                        .then(literal("reset")
                                .then(argument("id", StringArgumentType.word()).executes(context -> {
                                    String id = StringArgumentType.getString(context, "id");
                                    boolean reset = HudLayout.reset(id);
                                    context.getSource().sendFeedback(Text.literal(reset
                                            ? "Reset HUD position: " + id
                                            : "Unknown HUD id."));
                                    return 1;
                                })))
                        .then(literal("toggle")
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
                                })))
                        .then(literal("ambience")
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
                                })))
                ));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("hw")
                        .then(literal("help").executes(context -> {
                            context.getSource().sendFeedback(Text.literal(
                                    "HolyWorld shortcuts: /hw event, ah, mine1, mine2, daily, bp, buyer, mineskills, pvp, private, ps."));
                            return 1;
                        }))
                        .then(literal("event").executes(context -> sendHolyWorld(context, "event")))
                        .then(literal("ah").executes(context -> sendHolyWorld(context, "ah")))
                        .then(literal("mine1").executes(context -> sendHolyWorld(context, "warp mine1")))
                        .then(literal("mine2").executes(context -> sendHolyWorld(context, "warp mine2")))
                        .then(literal("daily").executes(context -> sendHolyWorld(context, "daily")))
                        .then(literal("bp").executes(context -> sendHolyWorld(context, "bp")))
                        .then(literal("buyer").executes(context -> sendHolyWorld(context, "buyer")))
                        .then(literal("mineskills").executes(context -> sendHolyWorld(context, "mineskills")))
                        .then(literal("pvp").executes(context -> sendHolyWorld(context, "warp pvp")))
                        .then(literal("private").executes(context -> sendHolyWorld(context, "warp private")))
                        .then(literal("ps").executes(context -> sendHolyWorld(context, "ps info")))
                ));
    }

    private static int sendHolyWorld(com.mojang.brigadier.context.CommandContext<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> context,
                                     String command) {
        Module helper = ModuleManager.get("holyworldhelper");
        if (helper == null || !helper.isEnabled()) {
            context.getSource().sendFeedback(Text.literal(
                    "Enable HolyWorldHelper in the Misc tab first."));
            return 0;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.player.networkHandler == null) {
            context.getSource().sendFeedback(Text.literal("Join a server first."));
            return 0;
        }
        client.player.networkHandler.sendChatCommand(command);
        context.getSource().sendFeedback(Text.literal("Sent /" + command));
        return 1;
    }
}
