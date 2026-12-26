# AiCheatClient

Fabric client scaffold for Minecraft **1.19.2** (Java 17).

## Build

Install JDK 17 and Gradle 8.7+, then run `gradle build`.
The distributable jar is written to `build/libs/`.

## Current foundation

- Custom 2D rendering facade and HUD widgets (Watermark, FPS, Coordinates).
- HUD positions saved in `config/aicheatclient-hud.properties`.
- In-game HUD chat commands: `/aichud list`, `/aichud move <id> <x> <y>`, `/aichud reset <id>`.
- Right Shift opens the custom category GUI.
- Left-click a module card to toggle implemented modules.
- Right-click a module card to open its settings.
- The settings screen has a Preview button that switches to the module's category and displays a visual mockup inside the GUI.
- A custom-styled main menu is accessible from the vanilla title screen.
- Feature catalog contains Render, Misc, Combat, Player and PVE sections. Unimplemented gameplay features are marked as `SOON`.

## Render preview

`Watermark`, `Coordinates`, `FPS`, `Ambience`, `CustomHand` and `ClausHat` have illustrative UI previews. Preview mockups do not claim that the corresponding gameplay/render module is implemented.

`ClausHat` replaces the old ChinaHat idea and is the planned Santa-hat cosmetic render.
