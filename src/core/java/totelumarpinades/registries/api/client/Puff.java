package totelumarpinades.registries.api.client;

/**
 * A soft cloud that stays in the world: dust, smoke, mist, breath. It always faces the camera, slows down with the air and
 * fades out where it touches the ground. {@link Client#puff} copies it, so the same object can be used for all of them.
 *
 * @since 1.2.0
 */
public final class Puff {
    public double x;
    public double y;
    public double z;
    /** Blocks per second. */
    public double speedX;
    public double speedY;
    public double speedZ;
    /** How fast the air stops it: after one second it keeps e^-drag of its speed. */
    public float drag = 2;
    /** How it gains speed downward, in blocks per second each second; negative, it rises. */
    public float weight;
    /** Seconds that it lasts. */
    public float life = 1;
    /** Half of its width in blocks when it appears, and when it is gone. */
    public float size = 0.2f;
    public float grown = 0.5f;
    /** 0xRRGGBB, as it looks in daylight. */
    public int color = 0xFFFFFF;
    /** From 0 to 1: how much it hides what is behind. */
    public float solid = 0.3f;
    /** Height of the ground under it, where it fades out; or something very low if it is far. */
    public double ground = -1e9;
}
