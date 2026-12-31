package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import totelumarpinades.registries.impl.ModCreature;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * 1.12.2 only draws the entities whose feet are in one of the cubes of 16 blocks that are in sight, and the neck of a giraffe
 * or the side of a whale would vanish at the edges of the screen. This is something like a lightning bolt that never falls: the
 * game draws those first and always, and it draws the creatures that do not fit in their cube.
 */
final class Beyond extends Entity {
    private static final Set<Entity> DRAWN = Collections.newSetFromMap(new IdentityHashMap<>());
    private static Beyond now;

    private Beyond(World world) {
        super(world);
        setSize(0, 0);
    }

    /** Whether it has already been drawn in this frame, so that the game does not do it again. */
    static boolean drawn(Entity e) {
        return DRAWN.contains(e);
    }

    /** Before each frame. */
    static void next() {
        DRAWN.clear();
    }

    /** Every tick. */
    static void tick() {
        World w = Minecraft.getMinecraft().world;
        if (w == null) {
            now = null;
            return;
        }
        if (now == null || now.world != w) now = new Beyond(w);
        if (!w.weatherEffects.contains(now)) w.weatherEffects.add(now);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
    }

    @Override
    public void onUpdate() {
    }

    @Override
    public boolean isInRangeToRender3d(double x, double y, double z) {
        return true;
    }

    /** All the light, so that nobody asks the world about the place where it is. */
    @Override
    /*? if >=1.12 {*/public int getBrightnessForRender()/*?} else {*//*public int getBrightnessForRender(float partial)*//*?}*/ {
        return Corners.FULL_BRIGHT;
    }

    static final class Painter extends Render<Beyond> {
        Painter(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(Beyond e) {
            return null;
        }

        @Override
        public void doRender(Beyond e, double x, double y, double z, float yaw, float partial) {
            DRAWN.clear();
            // The program of the shader packs for the entities begins right after this.
            if (Lens.shaded()) return;
            Frustum sight = null;
            BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
            for (Entity c : e.world.loadedEntityList) {
                if (!(c instanceof ModCreature) || fits(((ModCreature) c).sight()) || c.isGlowing()) continue;
                if (c == renderManager.renderViewEntity && renderManager.options.thirdPersonView == 0) continue;
                if (sight == null) {
                    sight = new Frustum();
                    sight.setPosition(renderManager.viewerPosX, renderManager.viewerPosY, renderManager.viewerPosZ);
                }
                if (!renderManager.shouldRender(c, sight, renderManager.viewerPosX, renderManager.viewerPosY, renderManager.viewerPosZ)) continue;
                if (c.posY >= 0 && c.posY < 256 && !e.world.isBlockLoaded(at.setPos(c))) continue;
                DRAWN.add(c);
                renderManager.renderEntityStatic(c, partial, false);
            }
        }

        /** In the cube of its feet: if the game does not see that one, it does not see it either. */
        private static boolean fits(AxisAlignedBB b) {
            return cube(b.minX) == cube(b.maxX) && cube(b.minY) == cube(b.maxY) && cube(b.minZ) == cube(b.maxZ);
        }

        private static int cube(double at) {
            return (int) Math.floor(at / 16);
        }
    }
}
