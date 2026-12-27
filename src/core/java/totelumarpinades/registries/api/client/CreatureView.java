package totelumarpinades.registries.api.client;

import totelumarpinades.registries.api.CreatureRef;
import totelumarpinades.registries.api.WorldRef;

import java.util.function.IntFunction;
import java.util.function.Supplier;

/**
 * How a creature is in this frame, already smoothed between ticks.
 *
 * @since 1.2.0
 */
public final class CreatureView {
    /** The same number on the server and its clients until it unloads. */
    public int id;
    /** Around it, for example to put its feet on the ground. */
    public WorldRef world;
    public double x;
    public double y;
    public double z;
    /** Degrees, as in the game: 0 looks to the south and grows clockwise. */
    public float bodyYaw;
    public float headYaw;
    public float headPitch;
    /** Ticks since it appeared for this client, with the fraction of this frame. */
    public double time;
    /** Blocks to the camera. */
    public float distance;
    /** Pixels of the screen that a block measures at that distance: what tells how much detail is needed. Counts the zoom. */
    public float pixels;
    /** How much light there is where it is, from 0, dark, to 1. Counts the hour. */
    public float light;
    /** 1 right after a blow, down to 0 in half a second. */
    public float hurt;
    /** Ticks since it died, or -1. */
    public float dead = -1;
    public float size = 1;
    public boolean onGround;
    public boolean inWater;
    /** Do not advance the animation. Nothing sets it yet: with shader packs it may be drawn twice in a frame, with the same {@link #time}. */
    public boolean still;
    /** What the server sets with {@link CreatureRef#slot(int, int)}. */
    public final int[] slots = new int[CreatureRef.SLOTS];

    private Object[] memory;
    private IntFunction<CreatureView> others;

    /** Library use only. */
    public void memory(Object[] box) {
        this.memory = box;
    }

    /** Your own notes about this creature: the same object until it unloads. */
    @SuppressWarnings("unchecked")
    public <T> T memory(Supplier<T> first) {
        if (memory == null) return first.get();
        if (memory[0] == null) memory[0] = first.get();
        return (T) memory[0];
    }

    /** Library use only. */
    public void others(IntFunction<CreatureView> find) {
        this.others = find;
    }

    /**
     * How another creature made with this library is in this same frame, for example the one that carries this one: to draw them
     * touching each other. Null if it is not around. It has everything but {@link #light}, and it is only good until you ask again.
     */
    public CreatureView other(int id) {
        return others == null ? null : others.apply(id);
    }
}
