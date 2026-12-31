# Totelum Core Registries

A library mod: one simple API for registries, events, commands, networking and configs, the same from Minecraft 1.7.10 to 26.4.1 on Forge, NeoForge, Fabric and Quilt. MIT license.

On its own it adds nothing to the game. Install it when another mod asks for it. On Fabric it also needs Fabric API.

## For mod authors

The API lives in `totelumarpinades.registries.api`. It is plain Java 8 with no Minecraft classes, so the same source file compiles for every version.

```java
public final class MyMod {
    private static final ModContext MOD = Totelum.mod("mymod");

    /** Call it from your Fabric, Forge or NeoForge entry point. In 1.12.2 and older, from pre-init. */
    public static void init() {
        MOD.tab("main").register();                       // tabs go before their items

        MOD.item("ruby").rarity(ItemSpec.Rarity.RARE).tab("main").register();
        MOD.item("ruby_apple").food(6, 0.8F).alwaysEdible().tab("main").register();
        MOD.block("ruby_ore").strength(3, 3).needsTool().tab("main").register();

        Config config = MOD.config("common");
        Config.Value<Boolean> greet = config.bool("greet", true, "Greets players when they join");
        config.load();

        Events.PLAYER_JOIN.register(player -> {
            if (greet.get()) player.sendTranslated("message.mymod.hello", player.name());
        });

        MOD.command("ruby").permission(0).runs(call -> call.reply("Hello, " + call.sender()));
    }
}
```

A creature has a mind, which only lives on the server, and a drawer, which only lives on the client:

```java
Entry<Object> rat = MOD.creature("rat").size(0.4F, 0.3F).health(4).weight(0.4).mind(body -> () -> {
    for (PlayerRef player : body.world().players()) {
        double x = body.x() - player.entity().x(), z = body.z() - player.entity().z();
        // It runs away from whoever is near, at five blocks per second.
        if (x * x + z * z < 36) body.drive((float) Math.toDegrees(Math.atan2(-x, z)), 5, 0);
    }
}).register();

Client.creature(rat, (view, layers) -> layers.skin(MESH, "mymod:textures/entity/rat.png", pose(view)));
```

### What it covers

| Area | How |
|---|---|
| Items, food, blocks, creative tabs, sounds | `mod.item`, `mod.block`, `mod.tab`, `mod.sound` |
| Any other registry | `mod.register(RegistryIds.X, name, factory)` with native objects |
| Events | `Events`: server started, stopping and tick; player join and leave; block break and place |
| Commands | `mod.command(name).permission(level).runs(...)` |
| Networking | `mod.channel(name)`, both directions, always on the game thread |
| Configs | `mod.config(name)`: commented file that repairs wrong values |
| Client: keys, HUD, screens, sounds, textures | `Client.key`, `Client.HUD`, `Client.open(UiScreen)`, `Client.sound`, `Client.texture` |
| Items drawn with their own mesh | `Client.mesh(item, mesh)` |
| Held items: zoom, buttons, crosshair, movement, arms | `Client.control(HeldControl)` |
| Item data and player inventory | `ItemRef.data` / `setData`, `PlayerRef.countItems`, `takeItems`, `give` |
| Entities: tick, damage, death, drops | `EntityEvents` |
| Living creatures | `mod.creature(name)`, `CreatureMind`, `CreatureRef`: movement, senses, pathfinding, what they remember |
| Skinned models with fur, dirt, levels of detail and textures of any size | `Client.creature`, `SkinnedMesh`, `CreatureLook` |
| Worn items with their own mesh | `ItemSpec.wear`, `Client.wear` |
| Smoke, breath and dust | `Client.puff` |
| The world: blocks, biome, light, weather, water, ground | `WorldRef` |
| Loader and version | `Totelum.platform()` |

`Entry.get()` and `PlayerRef.raw()` give the native Minecraft object when you need something the API does not cover.

As soon as a mod registers something, both the server and the client need this library. A mod that registers nothing, such as one that only changes what is seen, also works in servers without it: what it sends to them is not delivered.

### What it does not cover yet

Block entities with inventory, vehicles and projectiles, and world generation have no helper of their own. The ones that live in a registry can already be registered with `mod.register`.

### Differences between versions

- Blocks need the `mineable/*` tags from 1.17 on; before that, the tool comes from the kind of block.
- `HeldControl.arms` (posing the arms of the player) does nothing in 1.12.2 and older.
- 1.12.2 and older find blocks, items, entities, biomes, particles and sounds by their modern names; those that they do not have do nothing. There, advancements and loot tables go in `assets/<mod>/advancements` and `assets/<mod>/loot_tables`.
- Entity tags do not exist before 1.14, advancements before 1.12, the left hand and attack speed before 1.9, and spectators before 1.8: asking for them always says no.
- Before 1.12, recipes in JSON are read by the library, and in 1.7.10 the models too.
- Enchantments and biomes stopped being code registries: they are data files from 1.21 and 1.18.
- Creatures are bent by the graphics card, with OpenGL 3.3 or newer and, from 26.2, also with Vulkan. With a shader pack, or if the card cannot (in 1.12.2 and 1.16.5, on any Mac), the processor bends them and they have no fur.

## Building

You need JDK 25 to run Gradle. The other Java versions are downloaded when a build needs them.

```
./gradlew build -Pnodos=1.20.1-fabric
```

Use a version, a loader or a version-loader pair in `-Pnodos`, separated by commas. Without it, everything is built. The jars go to `dist/`.

- `src/core`: the API, plain Java 8
- `src/main`: Minecraft 1.13.2 and later
- `src/legacy`: Minecraft 1.12.2 and older, with the names of 1.12.2
- `src/ancient`: what those older versions do not have
- `entorno`: build logic and one file per Minecraft version

## Download

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/totelum-core-registries)

## License

[MIT](LICENSE)
