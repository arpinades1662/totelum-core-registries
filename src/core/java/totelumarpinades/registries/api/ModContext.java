package totelumarpinades.registries.api;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import totelumarpinades.registries.internal.Bridge;
import totelumarpinades.registries.internal.Names;

import java.util.function.Supplier;

/** Everything a mod can create. Use it during mod initialization. */
public final class ModContext {
    private final String id;
    private final Logger log;

    ModContext(String id) {
        this.id = Names.checkModId(id);
        this.log = LogManager.getLogger(id);
    }

    public String id() {
        return id;
    }

    public Logger log() {
        return log;
    }

    public ItemSpec item(String name) {
        return new ItemSpec(this, name);
    }

    /** Creates a block; unless told otherwise it also gets an item with the same name. */
    public BlockSpec block(String name) {
        return new BlockSpec(this, name);
    }

    public TabSpec tab(String name) {
        return new TabSpec(this, name);
    }

    /**
     * Creates a living creature.
     *
     * @since 1.2.0
     */
    public CreatureSpec creature(String name) {
        return new CreatureSpec(this, name);
    }

    /** Registers a sound event. The sound still needs its entry in sounds.json. */
    public Entry<Object> sound(String name) {
        String full = Names.id(id, name);
        return register(RegistryIds.SOUND_EVENT, name, () -> Bridge.get().createSound(full));
    }

    /**
     * Registers any object in any registry, with native Minecraft classes.
     *
     * @param registry id of the registry, see {@link RegistryIds}
     * @param factory  called when the loader opens that registry
     */
    public <T> Entry<T> register(String registry, String name, Supplier<? extends T> factory) {
        Entry<T> entry = new Entry<>(Names.checkId(registry), id, Names.checkPath(name));
        Bridge.get().register(entry, factory);
        return entry;
    }

    public CommandSpec command(String name) {
        return new CommandSpec(name);
    }

    /** A named network channel with messages in both directions. */
    public Channel channel(String name) {
        return Channel.of(Names.id(id, name));
    }

    /** Opens config/&lt;mod id&gt;-&lt;name&gt;.properties. */
    public Config config(String name) {
        return new Config(Bridge.get().platform().configDir().resolve(id + "-" + Names.checkPath(name) + ".properties"));
    }
}