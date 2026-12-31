package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
//? if <1.8 {
/*import net.minecraft.client.renderer.entity.RenderManager;
*///?}
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
//? if >=1.11 {
import net.minecraftforge.fml.common.registry.EntityEntry;
//?}
import totelumarpinades.registries.api.CreatureRef;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.CreatureView;
import totelumarpinades.registries.impl.CreatureTypes;
import totelumarpinades.registries.impl.ModCreature;
import totelumarpinades.registries.impl.WorldImpl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Gives every creature to the drawer of its mod. */
public final class Creatures {
    private static final Map<Class<?>, CreatureDrawer> DRAWERS = new ConcurrentHashMap<>();

    private Creatures() {
    }

    static void add(Entry<Object> type, CreatureDrawer drawer) {
        type.whenReady(t -> DRAWERS.put(/*? if >=1.11 {*/((EntityEntry) t).getEntityClass()/*?} else {*//*(Class<?>) t*//*?}*/, drawer));
    }

    /** Null if there is nothing to draw it with. */
    static CreatureDrawer drawer(ModCreature e) {
        return DRAWERS.get(e.getClass());
    }

    /** Before the game makes its renderers. */
    public static void register() {
        CreatureTypes.each((type, spec) -> RenderingRegistry.registerEntityRenderingHandler(type, m -> new DirectRenderer(m, spec)));
        /*? if >=1.8 {*/RenderingRegistry.registerEntityRenderingHandler(Beyond.class, Beyond.Painter::new);/*?} else {*//*Meshes.place();*//*?}*/
        ModCreature.seen = e -> {
            Object r = /*? if >=1.8 {*/Minecraft.getMinecraft().getRenderManager()/*?} else {*//*RenderManager.instance*//*?}*/.getEntityRenderObject(e);
            if (r instanceof DirectRenderer) ((DirectRenderer) r).expect(e);
        };
    }

    /** What a renderer knows of the creature it is drawing, and of those around it. */
    static final class Eye {
        final CreatureView view = new CreatureView();
        private final CreatureView near = new CreatureView();
        private float partial;

        Eye() {
            view.others(id -> {
                World w = Minecraft.getMinecraft().world;
                Entity e = w == null ? null : w.getEntityByID(id);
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
        v.id = e.getEntityId();
        if (v.world == null || v.world.raw() != e.world) v.world = new WorldImpl(e.world);
        v.x = e.lastTickPosX + (e.posX - e.lastTickPosX) * partial;
        v.y = e.lastTickPosY + (e.posY - e.lastTickPosY) * partial;
        v.z = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * partial;
        v.bodyYaw = turn(partial, e.prevRenderYawOffset, e.renderYawOffset);
        v.headYaw = turn(partial, e.prevRotationYawHead, e.rotationYawHead);
        v.headPitch = e.prevRotationPitch + (e.rotationPitch - e.prevRotationPitch) * partial;
        v.time = e.ticksExisted + (double) partial;
        Vec3d c = Lens.at();
        double dx = v.x - c.x, dy = v.y + e.height * 0.5 - c.y, dz = v.z - c.z;
        v.distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        v.pixels = zoom * Minecraft.getMinecraft().displayHeight * 0.5f / Math.max(0.1f, v.distance);
        v.hurt = e.hurtTime > 0 ? Math.max(0, (e.hurtTime - partial) / Math.max(1, e.maxHurtTime)) : 0;
        v.dead = e.getHealth() > 0 ? -1 : e.deathTime > 0 ? e.deathTime - 1 + partial : 0;
        v.size = e.size();
        v.onGround = e.onGround;
        v.inWater = e.isInWater();
        v.still = false;
        for (int i = 0; i < CreatureRef.SLOTS; i++) v.slots[i] = e.slot(i);
        v.memory(e.memory);
    }

    /** The short way round. */
    private static float turn(float partial, float from, float to) {
        return from + MathHelper.wrapDegrees(to - from) * partial;
    }
}
