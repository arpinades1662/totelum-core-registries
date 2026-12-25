# Changelog

## 1.1.0

- Screens, HUD, configurable keys and items drawn with their own meshes, the same code in every version.
- Item data: save and read texts in a stack with `ItemRef`.
- Player inventory: count, take and give items.
- Held items: take over the attack and use buttons, zoom, hide the crosshair and hand, place the arms of the player (not in 1.12.2), stop the player from running or walking and calm the sway of the view (`HeldControl`).
- The skin of the player, to draw its arms (`Client.skin`).
- Client sounds and textures made while playing, and entity events (`EntityEvents`).
- New events: a player places a block (`Events.BLOCK_PLACE`) and the resource packs are loaded again (`Client.RESOURCES_RELOADED`).
- 1.12.2: fireproof items do not burn, and names of blocks and items are found with the same keys as in newer versions.
- Mods made for 1.0.x work as they are.

## 1.0.1

- 1.21.10 and 1.21.11: fixed the "pack metadata" error that appeared in the log.
- Forge 1.12.2 to 1.18.2: entries are registered in the name of the mod that adds them, so Forge no longer logs a "dangerous alternative prefix" warning for each one.
- NeoForge 26.1.2 and newer: added the new icon property, which removes the deprecated logo warning.
- 1.12.2: fixed the warnings about the missing version and language file.
- No API changes: mods made for 1.0.0 work as they are.

## 1.0.0

- First public release: registries, creative tabs, events, commands, networking and configs.
