package dev.aicheatclient.hud;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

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
                                                        })))))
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
                                                "That module is not implemented in this foundation stage."));
                                        return 0;
                                    }
                                    module.toggle();
                                    context.getSource().sendFeedback(Text.literal(
                                            module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF")));
                                    return 1;
                                })))
                ));
    }
}
