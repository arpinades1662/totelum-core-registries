# Totelum Core Registries

A library mod: one simple API for registries, events, commands, networking and configs, the same from Minecraft 1.12.2 to 26.4.1 on Forge, NeoForge and Fabric. MIT license.

On its own it adds nothing to the game. Install it when another mod asks for it. On Fabric it also needs Fabric API.

## For mod authors

The API lives in `totelumarpinades.registries.api`. It is plain Java 8 with no Minecraft classes, so the same source file compiles for every version.

```java
public final class MyMod {
    private static final ModContext MOD = Totelum.mod("mymod");

    /** Call it from your Fabric, Forge or NeoForge entry point. In 1.12.2, from pre-init. */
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
| Loader and version | `Totelum.platform()` |

`Entry.get()` and `PlayerRef.raw()` give the native Minecraft object when you need something the API does not cover.

### What it does not cover yet

Block entities with inventory, new kinds of entities and world generation have no helper of their own. The ones that live in a registry can already be registered with `mod.register`.

### Differences between versions

- Blocks need the `mineable/*` tags from 1.17 on; before that, the tool comes from the kind of block.
- `HeldControl.arms` (posing the arms of the player) does nothing in 1.12.2.
- Enchantments and biomes stopped being code registries: they are data files from 1.21 and 1.18.

## Building

You need JDK 25 to run Gradle. The other Java versions are downloaded when a build needs them.

```
./gradlew build -Pnodos=1.20.1-fabric
```

Use a version, a loader or a version-loader pair in `-Pnodos`, separated by commas. Without it, everything is built. The jars go to `dist/`.

- `src/core`: the API, plain Java 8
- `src/main`: Minecraft 1.16.5 and later
- `src/legacy`: Minecraft 1.12.2
- `entorno`: build logic and one file per Minecraft version

## Download

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/totelum-core-registries)

## License

[MIT](LICENSE)
