# AiCheatClient

Fabric client project for Minecraft **1.19.2** (Java 17).

## Build

Install JDK 17 and Gradle 8.7+, then run `gradle build`.
The distributable jar is written to `build/libs/`.

## Client foundation

- Custom 2D drawing facade with Watermark, FPS and Coordinates HUD widgets.
- HUD positions saved in `config/aicheatclient-hud.properties`.
- HUD chat commands: `/aichud list`, `/aichud move <id> <x> <y>`, `/aichud reset <id>`.
- Right Shift opens the custom category GUI.
- Left-click a module card to toggle implemented modules.
- Right-click a module card to open its settings.
- Middle-click a module card to bind it. Press a keyboard key or mouse button; Backspace/Delete clears the bind.
- Keybinds persist in `config/aicheatclient-binds.properties`.
- Ambience supports client-side `clear`, `rain`, `storm` and `snow` modes. Use `/aichud ambience <mode>`, then enable Ambience.
- AutoSprint activates while moving forward.
- HolyWorldHelper uses direct server-style commands (no `/hw` prefix): `/event`, `/ah`, `/warp mine`, `/warp mine1`, `/warp mine2`, `/daily`, `/bp`, `/buyer`, `/mineskills` and `/ps info`. Enable HolyWorldHelper in Misc before using them.
- The custom main menu is accessible from the vanilla title screen.

## Category catalog

Render, Misc, Combat, Player and PVE. Entries marked `SOON` are placeholders and are not represented as finished features.

## Preview and visuals

The settings screen has a Preview button that returns to the module's category and shows a visual mockup. Watermark, Coordinates, FPS, Ambience, CustomHand and ClausHat have illustrative previews.

`ClausHat` is the Santa-hat cosmetic concept, replacing the old ChinaHat idea.
