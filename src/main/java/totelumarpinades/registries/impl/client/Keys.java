package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import totelumarpinades.registries.api.client.KeyRef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
//? if >=1.21.9 {
/*import totelumarpinades.registries.impl.Ids;
*///?}

/** Keys asked for by the mods. Fabric takes them right away; Forge and NeoForge, when their event arrives. */
public final class Keys {
    private static final List<KeyMapping> PENDING = new ArrayList<>();
    //? if >=1.21.9 {
    /*private static final Map<String, KeyMapping.Category> CATEGORIES = new HashMap<>();
    *///?}

    private Keys() {
    }

    static synchronized KeyRef create(String modId, String name, String defaultKey) {
        InputConstants.Key bound = InputConstants.getKey("key.keyboard." + defaultKey);
        //? if fabric && (<1.14.4 || (>=1.15 && <1.15.2)) {
        /*net.fabricmc.fabric.api.client.keybinding.FabricKeyBinding key = net.fabricmc.fabric.api.client.keybinding.FabricKeyBinding.Builder.create(
                totelumarpinades.registries.impl.Ids.of(modId + ":" + name), bound.getType(), bound.getValue(), category(modId)).build();
        net.fabricmc.fabric.api.client.keybinding.KeyBindingRegistry.INSTANCE.addCategory(category(modId));
        *///?} else {
        KeyMapping key = new KeyMapping("key." + modId + "." + name, bound.getType(), bound.getValue(), category(modId));
        //?}
        //? if fabric && >=26.1 {
        /*net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(key);
        *///?} elif fabric && (<1.14.4 || (>=1.15 && <1.15.2)) {
        /*net.fabricmc.fabric.api.client.keybinding.KeyBindingRegistry.INSTANCE.register(key);
        *///?} elif fabric {
        net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(key);
        //?} else {
        /*PENDING.add(key);
        *///?}
        return new Ref(key);
    }

    //? if >=1.21.9 {
    /*private static KeyMapping.Category category(String modId) {
        //? if neoforge {
        /^return CATEGORIES.computeIfAbsent(modId, id -> new KeyMapping.Category(Ids.of(id + ":main")));
        ^///?} else {
        return CATEGORIES.computeIfAbsent(modId, id -> KeyMapping.Category.register(Ids.of(id + ":main")));
        //?}
    }

    static synchronized void categories(Consumer<KeyMapping.Category> out) {
        CATEGORIES.values().forEach(out);
    }
    *///?} else {
    private static String category(String modId) {
        return "key.category." + modId + ".main";
    }
    //?}

    static synchronized void flush(Consumer<KeyMapping> out) {
        PENDING.forEach(out);
        PENDING.clear();
    }

    private static final class Ref implements KeyRef {
        private final KeyMapping key;

        Ref(KeyMapping key) {
            this.key = key;
        }

        @Override
        public boolean isDown() {
            return key.isDown();
        }

        @Override
        public boolean wasPressed() {
            return key.consumeClick();
        }

        @Override
        public String boundTo() {
            return key.getTranslatedKeyMessage()/*? if >=1.16 {*/.getString()/*?}*/;
        }
    }
}