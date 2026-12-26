# AiCheatClient

Fabric client for Minecraft **1.19.2** (Java 17).

## Build and install
Use the latest successful GitHub Actions workflow artifact. Install the jar in the Fabric `mods` directory together with Fabric API.

## GUI and controls
- Right Shift opens the dark-blue ClickGUI.
- Left-click toggles a module; right-click opens settings; middle-click assigns a keyboard or mouse bind.
- Module enabled states, settings, keybinds and HUD positions persist in the config directory.
- Scroll inside the module list to see every category entry.

## Implemented modules
- **Render:** Watermark (FPS + ping), Coordinates, FPS, client-side Ambience (clear/rain/storm/snow), TargetHUD, CPS, Keystrokes, Speedometer, CustomCrosshair, ArmorHUD with durability, PotionHUD with duration, TotemCounter.
- **Misc:** HolyWorldHelper forwards the known direct commands `/event`, `/ah`, `/warp mine`, `/warp mine1`, `/warp mine2`, `/daily`, `/bp`, `/buyer`, `/mineskills`, and `/ps info`. Enable it in Misc first.
- **Combat practice:** PracticeTarget selects a visible hostile mob by distance or lowest health for TargetHUD. It does not attack or rotate the camera.
- **Player:** AutoSprint supports Forward and Omni movement while respecting vanilla sprint conditions; IdleReminder displays inactivity but never simulates input.
- **PVE:** AutoMine selects a faster hotbar tool while the player manually holds the mining key and can restore the previous slot.

## HUD positioning
- `/aichud list`
- `/aichud move <id> <x> <y>`
- `/aichud reset <id>`
- `/aichud toggle <module>`
- `/aichud ambience clear|rain|storm|snow`

HUD IDs: `watermark`, `coordinates`, `fps`, `targethud`, `cps`, `keystrokes`, `speedometer`, `armorhud`, `potionhud`, `totemcounter`, `idle`.

## Not implemented
Killaura, AimAssist and TriggerBot remain disabled rather than automating attacks against players. CustomHand, ClausHat, FuntimeHelper, ReallyWorldHelper, Fly, AutoFarm and Nuker are also marked unavailable until proper, tested implementations are added. This client does not bypass server permissions or anti-cheat rules.
