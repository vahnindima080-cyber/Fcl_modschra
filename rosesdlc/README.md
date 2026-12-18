# rosesdlc

Standalone Fabric client project for Minecraft 1.21.11, targeting Java 21 and Fold Craft Launcher (FCL).

## Reference and interaction contract

- Five columns: Combat, Movement, Visuals, Player, Miscellaneous.
- Rose/magenta translucent panels, pale text, custom bundled font; no vanilla pixel font.
- Right Shift opens and closes the ClickGUI.
- Left click toggles a module.
- Right click opens that module's settings and bind controls.
- Bind capture supports keyboard and mouse buttons; Hold/Toggle behavior is configurable.
- Search field at the bottom; Inventory strip at the top.
- Persist module states, settings, and binds in a JSON config under the Minecraft config directory.
- Keep this project independent from ROSE / ZERO.

## Module inventory

The initial module catalogue follows the supplied specification exactly. Modules that cannot be implemented reliably on this Minecraft version must be marked unsupported/inactive rather than presented as working.

## Build target

- Minecraft: 1.21.11
- Java: 21
- Loader: Fabric
- Launcher target: FCL
