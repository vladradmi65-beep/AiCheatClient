package dev.aicheatclient.input;

import dev.aicheatclient.gui.ShaderGuiScreen;
import dev.aicheatclient.gui.HudEditorScreen;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public final class ClientKeybinds {
    private static final int MOUSE_BIND_BASE = 1000;
    private static KeyBinding openGui;
    private static KeyBinding openHudEditor;
    private static final Map<String, Boolean> PREVIOUS_STATE = new HashMap<>();

    private ClientKeybinds() {
    }

    public static void register() {
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aicheatclient.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.aicheatclient"
        ));

        openHudEditor = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aicheatclient.open_hud_editor", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F6, "category.aicheatclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ShaderGuiScreen());
                }
            }

            while (openHudEditor.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new HudEditorScreen());
            }
            tickModuleBinds(client);
            ModuleRuntime.tick(client);
        });
    }

    private static boolean isDown(long window, int code) {
        if (code >= MOUSE_BIND_BASE) {
            return GLFW.glfwGetMouseButton(window, code - MOUSE_BIND_BASE) == GLFW.GLFW_PRESS;
        }
        return GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
    }

    private static void tickModuleBinds(MinecraftClient client) {
        if (client.currentScreen != null || client.getWindow() == null) {
            return;
        }
        long handle = client.getWindow().getHandle();
        for (Module module : ModuleManager.getAll()) {
            int code = module.getKeyCode();
            if (!module.isImplemented() || code < 0) {
                continue;
            }
            boolean down = isDown(handle, code);
            boolean wasDown = PREVIOUS_STATE.getOrDefault(module.getId(), false);
            PREVIOUS_STATE.put(module.getId(), down);
            if (down && !wasDown) {
                module.toggle();
            }
        }
    }
}
