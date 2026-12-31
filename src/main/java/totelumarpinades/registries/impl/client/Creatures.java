package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import totelumarpinades.registries.api.CreatureRef;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.impl.EntityImpl;
import totelumarpinades.registries.impl.ModCreature;
import totelumarpinades.registries.impl.WorldImpl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//? if >=1.17 {
import net.minecraft.client.renderer.entity.EntityRendererProvider;
//?} else {
/*import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import java.util.function.Function;
*///?}

/** Gives every creature to the drawer of its mod, with what is common to all the versions of the game. */
public final class Creatures {
    /** Registers a renderer: each loader has its own way. */
    @FunctionalInterface
    public interface Out {
        //? if >=1.17 {
        void add(EntityType<ModCreature> type, EntityRendererProvider<ModCreature> renderer);
        //?} elif <1.15 {
        /*// It goes by the class, so there is only one for all of them.
        void add(Function<EntityRenderDispatcher, EntityRenderer<ModCreature>> renderer);
        *///?} else {
        /*void add(EntityType<ModCreature> type, Function<EntityRenderDispatcher, EntityRenderer<ModCreature>> renderer);
        *///?}
    }

    /** A renderer that wants to know which creatures are around, seen or not. */
    interface Host {
        void expect(ModCreature e);
    }

    private static final Map<Object, CreatureDrawer> DRAWERS = new ConcurrentHashMap<>();

    private Creatures() {
    }

    static void add(Entry<Object> type, CreatureDrawer drawer) {
        type.whenReady(t -> DRAWERS.put(t, drawer));
    }

    /** Null if there is nothing to draw it with. */
    static CreatureDrawer drawer(ModCreature e) {
        return DRAWERS.get(e.getType());
    }

    public static void register(Out out) {
        //? if >=1.21.9 {
        /*ModCreature.each((type, spec) -> out.add(type, c -> new QueuedRenderer(c, spec)));
        *///?} elif <1.15 {
        /*out.add(DirectRenderer::new);
        *///?} else {
        ModCreature.each((type, spec) -> out.add(type, c -> new DirectRenderer(c, spec)));
        //?}
        ModCreature.seen = e -> {
            Object r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
            if (r instanceof Host) ((Host) r).expect(e);
        };
    }

    /** What a renderer knows of the creature it is drawing, and of those around it. */
    static final class Eye {
        final CreatureView view = new CreatureView();
        private final CreatureView near = new CreatureView();
        private float partial;

        Eye() {
            view.others(id -> {
                Level w = Minecraft.getInstance().level;
                Entity e = w == null ? null : w.getEntity(id);
                if (!(e instanceof ModCreature)) return null;
                look(near, (ModCreature) e, partial, Lens.zoom());
                return near;
            });
        }

        void at(ModCreature e, float partial, float zoom, float light) {
            this.partial = partial;
            look(view, e, partial, zoom);
            view.light = light;
        }

        /** Nothing here keeps a world that the player has left. */
        void forget() {
            view.world = near.world = null;
            view.memory((Object[]) null);
            near.memory((Object[]) null);
        }
    }

    private static void look(CreatureView v, ModCreature e, float partial, float zoom) {
        v.id = e.getId();
        if (v.world == null || v.world.raw() != WorldImpl.of(e)) v.world = new WorldImpl(WorldImpl.of(e));
        v.x = Mth.lerp(partial, e.xOld, e.getX());
        v.y = Mth.lerp(partial, e.yOld, e.getY());
        v.z = Mth.lerp(partial, e.zOld, e.getZ());
        v.bodyYaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
        v.headYaw = Mth.rotLerp(partial, e.yHeadRotO, e.yHeadRot);
        v.headPitch = Mth.lerp(partial, e.xRotO, EntityImpl.pitch(e));
        v.time = e.tickCount + (double) partial;
        Vec3 c = Lens.at();
        double dx = v.x - c.x, dy = v.y + e.getBbHeight() * 0.5 - c.y, dz = v.z - c.z;
        v.distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        v.pixels = zoom * Minecraft.getInstance().getWindow().getHeight() * 0.5f / Math.max(0.1f, v.distance);
        v.hurt = e.hurtTime > 0 ? Math.max(0, (e.hurtTime - partial) / Math.max(1, e.hurtDuration)) : 0;
        v.dead = !e.isDeadOrDying() ? -1 : e.deathTime > 0 ? e.deathTime - 1 + partial : 0;
        v.size = e.size();
        v.onGround = EntityImpl.grounded(e);
        v.inWater = e.isInWater();
        v.still = false;
        for (int i = 0; i < CreatureRef.SLOTS; i++) v.slots[i] = e.slot(i);
        v.memory(e.memory);
    }

    /** Water takes a whole level of sky light per block, and a whale would be a black shape: here it takes much less. */
    static int sky(ModCreature e, BlockPos at, int sky) {
        int deep = 0;
        if (!e.isInWater()) return sky;
        Level w = WorldImpl.of(e);
        BlockPos.MutableBlockPos p = /*? if >=1.16 {*/at.mutable()/*?} else {*//*new BlockPos.MutableBlockPos(at)*//*?}*/;
        while (deep < 60 && w.getFluidState(p).is(FluidTags.WATER)) {
            p.move(Direction.UP);
            deep++;
        }
        return Math.max(sky, Math.round(w.getBrightness(LightLayer.SKY, p) - deep * 0.22f));
    }
}
