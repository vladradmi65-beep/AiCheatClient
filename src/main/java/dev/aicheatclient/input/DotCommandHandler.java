package dev.aicheatclient.input;

import dev.aicheatclient.gui.HudEditorScreen;
import dev.aicheatclient.audio.LocalMusicPlayer;
import dev.aicheatclient.hud.HudCommands;
import dev.aicheatclient.hud.HudLayout;
import dev.aicheatclient.module.Category;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Locale;

/** Handles local dot-prefixed utility commands without sending them to a server. */
public final class DotCommandHandler {
    private DotCommandHandler() { }

    public static boolean handle(String message) {
        if (message == null || !message.startsWith(".")) return false;
        String[] args = message.trim().split("\\s+");
        if (args.length == 0) return false;
        String root = args[0].substring(1).toLowerCase(Locale.ROOT);
        if (!root.equals("aiconfig") && !root.equals("aicconfig")
                && !root.equals("aichud") && !root.equals("aimusic") && !root.equals("aihelp")) return false;

        MinecraftClient client = MinecraftClient.getInstance();
        switch (root) {
            case "aihelp" -> help(client);
            case "aiconfig", "aicconfig" -> config(client, args);
            case "aichud" -> hud(client, args);
            case "aimusic" -> music(client, args);
            default -> { return false; }
        }
        return true;
    }

    private static void help(MinecraftClient client) {
        feedback(client, "AiCheatClient local commands:");
        feedback(client, ".aiconfig save <name> | load <name> | delete <name> | list");
        feedback(client, ".aichud edit | list | move <id> <x> <y> | reset <id|all>");
        feedback(client, ".aichud toggle <visual-module> | ambience <clear|rain|storm|snow>");
        feedback(client, ".aimusic list | play <file.wav> | pause | resume | stop");
    }

    private static void config(MinecraftClient client, String[] args) {
        if (args.length < 2) {
            feedback(client, "Usage: .aiconfig <save|load|delete|list> [name]");
            return;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        if ("list".equals(action)) {
            List<String> profiles = ConfigProfiles.list();
            feedback(client, profiles.isEmpty() ? "No saved profiles."
                    : "Profiles: " + String.join(", ", profiles));
            return;
        }
        if (args.length != 3) {
            feedback(client, "Usage: .aiconfig " + action + " <name>");
            return;
        }
        String name = args[2];
        boolean success;
        String verb;
        switch (action) {
            case "save" -> { success = ConfigProfiles.save(name); verb = "Saved"; }
            case "load" -> { success = ConfigProfiles.load(name); verb = "Loaded"; }
            case "delete" -> { success = ConfigProfiles.delete(name); verb = "Deleted"; }
            default -> { feedback(client, "Unknown action. Use save, load, delete or list."); return; }
        }
        feedback(client, success ? verb + " profile: " + name
                : "Could not " + action + " profile. Check its name and whether it exists.");
    }

    private static void hud(MinecraftClient client, String[] args) {
        if (args.length < 2) {
            feedback(client, "Usage: .aichud <edit|list|move|reset|toggle|ambience>");
            return;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        switch (action) {
            case "edit" -> HudCommands.openEditor();
            case "list" -> feedback(client,
                    "HUDs: watermark, coordinates, directionhud, biomehud, worldtimehud, pinghud, fps, targethud, cps, keystrokes, speedometer, armorhud, potionhud, totemcounter, cooldownhud.");
            case "move" -> move(client, args);
            case "reset" -> reset(client, args);
            case "toggle" -> toggle(client, args);
            case "ambience" -> ambience(client, args);
            default -> feedback(client, "Unknown HUD action. Use .aihelp for commands.");
        }
    }

    private static void move(MinecraftClient client, String[] args) {
        if (args.length != 5) {
            feedback(client, "Usage: .aichud move <id> <x> <y>");
            return;
        }
        try {
            String id = args[2];
            int x = Integer.parseInt(args[3]);
            int y = Integer.parseInt(args[4]);
            boolean moved = x >= 0 && y >= 0 && HudLayout.move(id, x, y);
            feedback(client, moved ? "Moved " + id + " to " + x + ", " + y + "."
                    : "Unknown HUD id or invalid coordinates.");
        } catch (NumberFormatException exception) {
            feedback(client, "Coordinates must be whole numbers.");
        }
    }

    private static void reset(MinecraftClient client, String[] args) {
        if (args.length != 3) {
            feedback(client, "Usage: .aichud reset <id|all>");
            return;
        }
        if ("all".equalsIgnoreCase(args[2])) {
            HudLayout.resetAll();
            feedback(client, "Reset all HUD positions.");
            return;
        }
        boolean reset = HudLayout.reset(args[2]);
        feedback(client, reset ? "Reset HUD position: " + args[2] : "Unknown HUD id.");
    }

    private static void toggle(MinecraftClient client, String[] args) {
        if (args.length != 3) {
            feedback(client, "Usage: .aichud toggle <visual-module>");
            return;
        }
        Module module = ModuleManager.get(args[2]);
        if (module == null || !module.isImplemented()
                || (module.getCategory() != Category.RENDER && module.getCategory() != Category.INTERFACE)) {
            feedback(client, "Only implemented visual modules can be toggled with this command.");
            return;
        }
        module.toggle();
        feedback(client, module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF"));
    }

    private static void ambience(MinecraftClient client, String[] args) {
        if (args.length != 3) {
            feedback(client, "Usage: .aichud ambience <clear|rain|storm|snow>");
            return;
        }
        String mode = args[2].toLowerCase(Locale.ROOT);
        if (!ModuleRuntime.setAmbienceMode(mode)) {
            feedback(client, "Modes: clear, rain, storm, snow.");
            return;
        }
        feedback(client, "Ambience mode: " + mode + ". Enable Ambience to apply it.");
    }

    private static void music(MinecraftClient client, String[] args) {
        if (args.length < 2) {
            feedback(client, "Usage: .aimusic <list|play <file.wav>|pause|resume|stop>");
            return;
        }
        String result = switch (args[1].toLowerCase(Locale.ROOT)) {
            case "list" -> LocalMusicPlayer.listTracks();
            case "play" -> args.length == 3 ? LocalMusicPlayer.play(args[2])
                    : "Usage: .aimusic play <file.wav>";
            case "pause" -> LocalMusicPlayer.pause();
            case "resume" -> LocalMusicPlayer.resume();
            case "stop" -> LocalMusicPlayer.stop();
            default -> "Use list, play, pause, resume or stop.";
        };
        feedback(client, result);
    }

    private static void feedback(MinecraftClient client, String message) {
        if (client.player != null) client.player.sendMessage(Text.literal(message), false);
        else if (client.inGameHud != null) client.inGameHud.getChatHud().addMessage(Text.literal(message));
    }
}
