# AiCheatClient

Visual-focused Fabric client for Minecraft **1.19.2** (Java 17).

## Build and install
Use the latest successful GitHub Actions workflow artifact. Install the jar in the Fabric `mods` directory together with Fabric API.

## GUI and controls
- Right Shift opens the ClickGUI.
- Left-click toggles a module; right-click opens settings; middle-click assigns a keyboard or mouse bind.
- Module enabled states, settings, keybinds and HUD positions persist in the config directory.
- Drag HUD elements with `/aichud edit`.

## Modules
- **Render:** Watermark (FPS + ping), Coordinates, FPS, client-side Ambience (clear/rain/storm/snow), TargetHUD (only the visible living entity under the crosshair), TargetESP (visible crosshair target only; no wall bypass), CPS, Keystrokes, Speedometer, CustomCrosshair, ArmorHUD, PotionHUD, TotemCounter, CooldownHUD, and WinterTheme.
- **Player:** AutoSprint only. It respects normal vanilla sprint conditions and supports Forward or Omni movement.

Combat automation, combat targeting, server command helpers, mining/farming automation, and other non-visual gameplay modules have been removed. The client does not bypass server permissions or anti-cheat rules.

## HUD commands
- `/aichud list`
- `/aichud edit`
- `/aichud move <id> <x> <y>`
- `/aichud reset <id>`
- `/aichud reset all`
- `/aichud toggle <module>`
- `/aichud ambience clear|rain|storm|snow`
