# AiCheatClient

Fabric client project for Minecraft **1.19.2** (Java 17).

## Build

Install JDK 17 and Gradle 8.7+, then run `gradle build`.
The distributable jar is written to `build/libs/`.

## Client foundation

- Right Shift opens the custom dark-blue GUI.
- Left-click a module card to enable or disable it.
- Right-click a module card to open settings. Slider, toggle and mode settings persist in `config/aicheatclient-settings.properties`.
- Middle-click a module card to bind it. Press a keyboard key or mouse button; Backspace/Delete clears the bind.
- Keybinds persist in `config/aicheatclient-binds.properties`.
- HUD widgets: Watermark (with FPS and ping), Coordinates, FPS, TargetHUD, CPS and CustomCrosshair.
- HUD positions persist in `config/aicheatclient-hud.properties`; use `/aichud move <id> <x> <y>` and `/aichud reset <id>`.
- Ambience supports client-side `clear`, `rain`, `storm` and `snow` modes. Use `/aichud ambience <mode>`, then enable Ambience.
- AutoSprint follows vanilla sprint conditions.
- AutoMine selects the best tool in the hotbar while the player manually holds the mining key.
- HolyWorldHelper uses direct server-style commands (no `/hw` prefix): `/event`, `/ah`, `/warp mine`, `/warp mine1`, `/warp mine2`, `/daily`, `/bp`, `/buyer`, `/mineskills` and `/ps info`. Enable HolyWorldHelper in Misc before using them.

## Combat modules

- Killaura supports player/mob filters, target priority, range, optional rotation and line-of-sight filtering.
- AimAssist smoothly adjusts the camera while the attack key is held.
- TriggerBot reacts to a living entity under the crosshair.
- All combat attacks use the normal client interaction manager and vanilla attack cooldown. There is no reach spoofing, custom packet injection or anti-cheat bypass; the server remains authoritative and may reject attacks outside its rules.

## Modules not marked implemented

CustomHand, ClausHat, FuntimeHelper, ReallyWorldHelper, AntiAFK, Fly, AutoFarm and Nuker remain disabled placeholders. They are not advertised as working features yet.
