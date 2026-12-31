package totelumarpinades.registries.impl;

import net.minecraft.util.ResourceLocation;
//? if >=1.12 {
import net.minecraftforge.event.RegistryEvent;
//?}
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
//? if >=1.12 {
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
//?}
import totelumarpinades.registries.api.Entry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Keeps the registrations until Forge opens each registry. */
public final class Registrar {
    /** Names that Forge used in 1.12.2 and their modern ones. */
    private static final Map<String, String> MODERN = new HashMap<>();

    static {
        MODERN.put("minecraft:items", "minecraft:item");
        MODERN.put("minecraft:blocks", "minecraft:block");
        MODERN.put("minecraft:soundevents", "minecraft:sound_event");
        MODERN.put("minecraft:potions", "minecraft:mob_effect");
        MODERN.put("minecraft:potiontypes", "minecraft:potion");
        MODERN.put("minecraft:enchantments", "minecraft:enchantment");
        MODERN.put("minecraft:biomes", "minecraft:worldgen/biome");
        MODERN.put("minecraft:entities", "minecraft:entity_type");
        MODERN.put("minecraft:villagerprofessions", "minecraft:villager_profession");
    }

    private static final class Pending<T> {
        final Entry<T> entry;
        final Supplier<? extends T> factory;

        Pending(Entry<T> entry, Supplier<? extends T> factory) {
            this.entry = entry;
            this.factory = factory;
        }
    }

    private static final Map<String, List<Pending<?>>> QUEUE = new LinkedHashMap<>();

    private static volatile boolean used;

    /** Whether a mod has registered something: then both sides need this library. Until then, either of them can do without it. */
    static boolean used() {
        return used;
    }

    static synchronized <T> void add(Entry<T> entry, Supplier<? extends T> factory) {
        used = true;
        QUEUE.computeIfAbsent(entry.registry(), k -> new ArrayList<>()).add(new Pending<>(entry, factory));
    }

    private static final Map<String, List<Object>> DONE = new HashMap<>();

    public static List<Object> registered(String registry) {
        return DONE.getOrDefault(registry, new ArrayList<>());
    }

    static synchronized List<String> forgotten() {
        List<String> names = new ArrayList<>();
        QUEUE.values().forEach(l -> l.forEach(p -> names.add(p.entry.toString())));
        return names;
    }

    private static synchronized List<Pending<?>> take(String registry) {
        List<Pending<?>> list = QUEUE.remove(registry);
        return list == null ? new ArrayList<>() : list;
    }

    //? if <1.12 {
    /*// When every mod has said what it wants, in the order in which later Forge asks for it.
    static void all() {
        for (String r : new String[]{"block", "item", "entity_type", "sound_event", "mob_effect", "potion", "enchantment", "worldgen/biome", "villager_profession"}) {
            for (Pending<?> p : take("minecraft:" + r)) owned(p);
        }
    }
    *///?} else {
    // Raw on purpose: that way Forge sends the event of every registry.
    @SuppressWarnings("rawtypes")
    @SubscribeEvent
    public void onRegister(RegistryEvent.Register event) {
        String name = event.getName().toString();
        for (Pending<?> p : take(MODERN.getOrDefault(name, name))) owned(event.getRegistry(), p);
    }
    //?}

    /** Forge blames the active mod for each name: it has to be the owner of the entry, not this library. */
    @SuppressWarnings("rawtypes")
    private static void owned(/*? if >=1.12 {*/IForgeRegistry registry, /*?}*/Pending<?> p) {
        Loader loader = Loader.instance();
        ModContainer before = loader.activeModContainer();
        ModContainer owner = loader.getIndexedModList().get(p.entry.id().split(":")[0]);
        if (owner != null) loader.setActiveModContainer(owner);
        try {
            register(/*? if >=1.12 {*/registry, /*?}*/p);
        } finally {
            loader.setActiveModContainer(before);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> void register(/*? if >=1.12 {*/IForgeRegistry registry, /*?}*/Pending<T> p) {
        T object = p.factory.get();
        if (object == null) throw new NullPointerException("The factory of " + p.entry + " returned null");
        //? if >=1.12 {
        IForgeRegistryEntry entry = (IForgeRegistryEntry) object;
        // The types of entities come with it from their builder, and it cannot be given twice.
        if (entry.getRegistryName() == null) entry.setRegistryName(new ResourceLocation(p.entry.id()));
        // Until 1.12.1 Forge puts those in their registry by itself.
        /*? if <1.12.2 {*//*if (registry.getValue(entry.getRegistryName()) != entry)*//*?}*/
        registry.register(entry);
        //?} else {
        /*// The creatures are already in their place.
        if (!p.entry.registry().equals("minecraft:entity_type")) Shelf.put(object, p.entry.id());
        *///?}
        DONE.computeIfAbsent(p.entry.registry(), k -> new ArrayList<>()).add(object);
        p.entry.bind(object);
    }
}
