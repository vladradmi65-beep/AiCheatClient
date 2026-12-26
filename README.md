# AiCheatClient

Fabric client scaffold for Minecraft **1.19.2** (Java 17).

## Build

Install JDK 17 and Gradle 8.7+, then run `gradle build`.
The distributable jar is written to `build/libs/`.

## First-stage foundation

- Custom 2D rendering facade and HUD widgets (Watermark, FPS, Coordinates).
- HUD positions saved in `config/aicheatclient-hud.properties`.
- In-game HUD chat commands: `/aichud list`, `/aichud move <id> <x> <y>`, `/aichud reset <id>`.
- Right Shift opens the custom category GUI.
- A custom-styled main menu is accessible from the vanilla title screen.
- Feature catalog contains the planned Render, Misc, Combat, Player and PVE sections. Unimplemented gameplay features are visibly marked as `SOON` and are not presented as working.

## Planned visual item

`ClausHat` replaces the old ChinaHat idea and belongs to Render. Its actual in-world rendering is planned for the dedicated Render implementation stage.
