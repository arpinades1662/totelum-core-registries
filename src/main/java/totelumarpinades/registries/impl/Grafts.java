//? if forge && <1.15.2 {
/*package totelumarpinades.registries.impl;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.impl.client.ClientGrafts;

// Forge brings no Mixin until 1.15.2: META-INF/grafts.js does here what the mixins do in the rest, and calls this.
public final class Grafts {
    private Grafts() {
    }

    public static void tick(LivingEntity e) {
        EntityHooks.tick(e);
    }

    public static void die(LivingEntity e, DamageSource source) {
        EntityHooks.die(e, source);
    }

    // What is left of the hit; if the listeners left it in nothing, not even a number.
    public static float hurt(LivingEntity e, DamageSource source, float amount) {
        float left = EntityHooks.hurt(e, source, amount);
        return amount > 0 && !(left > 0) ? Float.NaN : left;
    }

    public static boolean lost(LivingEntity e, DamageSource source, float amount) {
        return Float.isNaN(amount);
    }

    public static boolean drops(LivingEntity e, DamageSource source, boolean byPlayer) {
        return EntityHooks.drops(e);
    }

    //? if <1.14 {
    /^// The creatures with a loot table ask for themselves, and the rest here.
    public static boolean loot(LivingEntity e) {
        return EntityHooks.drops(e);
    }

    public static boolean things(LivingEntity e) {
        return !(e instanceof net.minecraft.world.entity.Mob) && EntityHooks.drops(e);
    }
    ^///?}

    public static boolean sprint(LivingEntity e, boolean value) {
        return value && (!Totelum.platform().isClient() || ClientGrafts.sprints(e));
    }

    public static void place(BlockPlaceContext context, BlockState state) {
        PlaceHooks.place(context, state);
    }
}
*///?}
