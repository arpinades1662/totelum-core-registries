package totelumarpinades.registries.impl;

import net.minecraft.network.chat.Component;
import totelumarpinades.registries.api.Line;
//? if <1.19 {
/*import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
*///?}

public final class Texts {
    private Texts() {
    }

    public static Component plain(String text) {
        //? if >=1.19 {
        return Component.literal(text);
        //?} else {
        /*return new TextComponent(text);
        *///?}
    }

    public static Component translated(String key, Object... args) {
        Object[] a = args.clone();
        for (int i = 0; i < a.length; i++) {
            if (a[i] instanceof Line) a[i] = translated(((Line) a[i]).key, ((Line) a[i]).args);
            // From 1.20.3 on, the game does not know how to send anything else.
            else if (!(a[i] instanceof Component || a[i] instanceof Number || a[i] instanceof Boolean)) a[i] = String.valueOf(a[i]);
        }
        //? if >=1.19 {
        return Component.translatable(key, a);
        //?} else {
        /*return new TranslatableComponent(key, a);
        *///?}
    }
}