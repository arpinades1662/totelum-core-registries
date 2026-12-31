# Changelog

## 1.4.0

- Every version of Minecraft from 1.7.10 to 26.4.1 that has an official Forge, NeoForge or Fabric, with the whole library: also creatures, meshes, screens and clothes. The Fabric jar works on Quilt.
- The API is the same. A mod made for 1.3.0 works without changes.
- Fixed on Quilt: the mod did not load, because it asked for a newer Fabric loader than the one Quilt says it has. In 26.4 and 26.4.1 it is still so, because Fabric API asks for it.
- In 1.14 and 1.15, the commands of a mod that come by RCON always run in the thread of the world. Out of it, chests do not exist.
- Fixed in 1.16.5: the clouds (`Client.puff`) were brighter than their color.
- What each old version cannot do is in the README.

## 1.3.0

- What any item of any mod is worth in a fight: armor, toughness, damage, speed, set and enchantments (`Gear`).
- Mobs can be dressed, armed, enchanted and made stronger (`EntityRef.setGear`, `ItemRef.enchant`, `EntityRef.modify`), and it is known how each one fights (`EntityRef.arms`).
- `EntityEvents.appear`: every living thing that enters the world, once it is ready.
- Mobs can be spawned as the game does it, one by one or by the rules of each place, and the monsters of a world can be counted against its limit (`WorldRef.spawnReady`, `spawnNaturally`, `monsters`, `monsterLimit`).
- Players: their hotbar and the time they have played.
- Something of your own in the inventory of the player (`Client.INVENTORY`) and tooltips in any drawing (`Canvas.tooltip`).
- `ItemRef.wrap`: the one of a native stack, for those who work with the API of another mod.
- All of it in every version. 1.12.2 has no item or creature tags, so `isIn` always says no there.
- Fixed in 1.12.2: the events of the client (`Client.HUD`, `Client.TICK`…) never came if no mod had a key, a screen or a model of its own.

## 1.2.0

- Creatures: living animals with their own size, senses and mind (`MOD.creature`), the same code in every version.
- Creatures can hold on to things: with `CreatureRef.ghost` they climb trunks, hang from branches or go into the ground.
- Entities can be held and carried (`EntityRef.hold`) and run out of breath (`EntityRef.air`). Amphibious creatures do not drown and climb out of the water by themselves.
- Skinned models bent by the graphics card, also with Vulkan: smooth bones and weights, fur, dirt, levels of detail and filtered textures of any size (`Client.creature`, `SkinnedMesh`). One can be drawn holding on to another: `CreatureView.other` tells how that one is in the same frame.
- Worn items with their own mesh (`ItemSpec.wear`, `Client.wear`) and soft clouds for smoke, breath or dust (`Client.puff`).
- World questions for natural behaviour: biome, light, weather, water, ground and time (`WorldRef`).
- Creatures can break and place blocks, always under the `mobGriefing` rule (`WorldRef.setBlock`, `WorldRef.breakBlock`).
- Players: a translated line over the hotbar, translated texts inside others (`Line`) and the item in use.
- Screens can read keys (`UiScreen.key`) and draw images as sharp as the screen (`Canvas.scale`). Held items can use the mouse wheel and slow the view down while they zoom (`HeldControl`).
- `EntityEvents.drops` only decides about the loot: what the entity carried, such as the saddle or the chest of a donkey, always falls.
- Forge and NeoForge: a client can enter servers that do not have this library if none of its mods registers anything, such as those that only change what is seen.
- 1.12.2: entities, biomes, particles and sounds also go by their modern names. Client and server can have different versions of this library, from this one on.

### Fixed since 1.0.1

- A config file with a mistake in it, or that cannot be written, no longer closes the game: the log says so and the good values are kept.
- Fabric: `Events.PLAYER_JOIN` and `Events.PLAYER_LEAVE` fire at the same moment as in Forge and NeoForge, and always in the thread of the server.
- Any object can be an argument of a translated text: from 1.20.3 on, some of them disconnected the player.
- A creative tab can have a block as its icon.

### From 1.1.0, which was not released on its own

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
