# AiCheatClient

Fabric client project for Minecraft **1.19.2** (Java 17).

## Build and install

The latest successful GitHub Actions build uploads `AiCheatClient-1.19.2` as a workflow artifact. Put the built mod jar in the `mods` folder with Fabric API installed.

## Client and visuals

- Right Shift opens the dark-blue GUI.
- Left-click toggles implemented modules, right-click opens settings, middle-click sets a key or mouse bind.
- Sliders, toggles and mode options save to `config/aicheatclient-settings.properties`.
- HUD widgets: Watermark (FPS and ping), Coordinates, FPS, TargetHUD, CPS, CustomCrosshair, ArmorHUD, PotionHUD, TotemCounter and IdleReminder.
- HUD positions save to `config/aicheatclient-hud.properties`; use `/aichud move <id> <x> <y>` and `/aichud reset <id>`.
- Ambience supports client-side `clear`, `rain`, `storm` and `snow` modes.

## Gameplay utilities

- AutoSprint uses vanilla sprint conditions.
- AutoMine chooses the fastest tool in the hotbar while you manually hold the mining key.
- IdleReminder shows inactivity on screen; it never simulates movement or input.
- HolyWorldHelper forwards direct server-style commands (no `/hw` prefix): `/event`, `/ah`, `/warp mine`, `/warp mine1`, `/warp mine2`, `/daily`, `/bp`, `/buyer`, `/mineskills` and `/ps info`.

## Combat practice

- PracticeTarget tracks nearby visible hostile mobs for TargetHUD. It never attacks or turns the camera.
- Killaura, AimAssist and TriggerBot are intentionally disabled; automated attacks or aim against other players are not included.

## Not implemented

CustomHand, ClausHat, FuntimeHelper, ReallyWorldHelper, Fly, AutoFarm and Nuker remain marked unavailable until real implementations are added.
