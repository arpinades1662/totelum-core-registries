package totelumarpinades.registries.impl;

import net.minecraft.core.Registry;
import totelumarpinades.registries.api.Entry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

//? if forge && <1.19 {
/*import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import net.minecraftforge.registries.RegistryManager;
*///?}
//? if forge && >=1.19 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.RegisterEvent;
*///?}
//? if neoforge {
/*import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

/** Fabric registers right away; Forge and NeoForge wait for the turn of each registry. */
final class Registrar {
    private static final class Pending<T> {
        final Entry<T> entry;
        final Supplier<? extends T> factory;

        Pending(Entry<T> entry, Supplier<? extends T> factory) {
            this.entry = entry;
            this.factory = factory;
        }

        T create() {
            T object = factory.get();
            if (object == null) throw new NullPointerException("The factory of " + entry + " returned null");
            return object;
        }
    }

    private static final Map<String, List<Pending<?>>> QUEUE = new LinkedHashMap<>();

    //? if forge || neoforge {
    /*private static volatile boolean used;

    // Whether a mod has registered something: then both sides need this library. Until then, either of them can do without it.
    static boolean used() {
        return used;
    }
    *///?}

    private Registrar() {
    }

    static <T> void add(Entry<T> entry, Supplier<? extends T> factory) {
        //? if fabric {
        vanilla(new Pending<>(entry, factory));
        //?} else {
        /*used = true;
        synchronized (QUEUE) {
            QUEUE.computeIfAbsent(entry.registry(), k -> new ArrayList<>()).add(new Pending<>(entry, factory));
        }
        *///?}
    }

    private static <T> void vanilla(Pending<T> p) {
        T object = p.create();
        Registry.register(Ids.registry(p.entry.registry()), Ids.of(p.entry.id()), object);
        p.entry.bind(object);
    }

    private static List<Pending<?>> take(String registry) {
        synchronized (QUEUE) {
            List<Pending<?>> list = QUEUE.remove(registry);
            return list == null ? new ArrayList<>() : list;
        }
    }

    /** Reports what no registry has picked up: a wrong id or a registration that came too late. */
    static List<String> forgotten() {
        List<String> names = new ArrayList<>();
        synchronized (QUEUE) {
            QUEUE.values().forEach(l -> l.forEach(p -> names.add(p.entry.toString())));
        }
        return names;
    }

    //? if neoforge || (forge && >=1.19) {
    /*static void onRegister(RegisterEvent event) {
        for (Pending<?> p : take(Ids.of(event.getRegistryKey()))) register(event, p);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T> void register(RegisterEvent event, Pending<T> p) {
        T object = p.create();
        event.register((ResourceKey) event.getRegistryKey(), Ids.of(p.entry.id()), () -> object);
        p.entry.bind(object);
    }
    *///?}

    //? if forge && <1.17 {
    /*private static void activate(ModContainer mod, Object extension) {
        ModLoadingContext.get().setActiveContainer(mod, extension);
    }
    *///?}
    //? if forge && >=1.17 && <1.19 {
    /*private static void activate(ModContainer mod, Object extension) {
        ModLoadingContext.get().setActiveContainer(mod);
    }
    *///?}

    //? if forge && <1.19 {
    /*static final class Listener {
        // Raw on purpose: that way Forge sends the event of every registry.
        @SuppressWarnings({"unchecked", "rawtypes"})
        @SubscribeEvent
        public void onRegister(RegistryEvent.Register event) {
            //? if <1.14 {
            /^String name = Before14.registry(event.getName().toString());
            ^///?} else {
            String name = event.getName().toString();
            //?}
            for (Pending<?> p : take(name)) owned(event.getRegistry(), p);
            if (!name.equals("minecraft:item")) return;
            // Registries that Forge does not manage have no event of their own.
            List<String> vanillaOnly = new ArrayList<>();
            synchronized (QUEUE) {
                for (String id : QUEUE.keySet()) {
                    if (RegistryManager.ACTIVE.getRegistry(new ResourceLocation(forge(id))) == null) vanillaOnly.add(id);
                }
            }
            for (String id : vanillaOnly) take(id).forEach(Registrar::vanilla);
        }

        private static String forge(String id) {
            //? if <1.14 {
            /^return Before14.forge(id);
            ^///?} else {
            return id;
            //?}
        }

        // Forge blames the active mod for each name: it has to be the owner of the entry, not this library.
        @SuppressWarnings("rawtypes")
        private static void owned(IForgeRegistry registry, Pending<?> p) {
            ModContainer before = ModLoadingContext.get().getActiveContainer();
            Object extension = ModLoadingContext.get().extension();
            ModContainer owner = ModList.get().getModContainerById(new ResourceLocation(p.entry.id()).getNamespace()).orElse(null);
            if (owner != null) activate(owner, null);
            try {
                register(registry, p);
            } finally {
                activate(before, extension);
            }
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static <T> void register(IForgeRegistry registry, Pending<T> p) {
            T object = p.create();
            ((IForgeRegistryEntry) object).setRegistryName(new ResourceLocation(p.entry.id()));
            registry.register((IForgeRegistryEntry) object);
            p.entry.bind(object);
        }
    }
    *///?}
}