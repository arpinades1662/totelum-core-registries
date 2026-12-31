//? if <1.9 {
package totelumarpinades.registries.old.ways;

import net.minecraft.pathfinding.PathNodeType;

/** A place on the way, as they are since 1.9. */
public class PathPoint {
    public final int x;
    public final int y;
    public final int z;
    public float totalPathDistance;
    public float distanceToTarget;
    public float distanceFromOrigin;
    public float costMalus;
    public PathPoint previous;
    public boolean visited;
    public PathNodeType nodeType = PathNodeType.BLOCKED;
    int index = -1;

    public PathPoint(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public float distanceTo(PathPoint p) {
        float dx = p.x - x, dy = p.y - y, dz = p.z - z;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public float distanceManhattan(PathPoint p) {
        return Math.abs(p.x - x) + Math.abs(p.y - y) + Math.abs(p.z - z);
    }

    /** Whether it is waiting in a {@link PathHeap}. */
    public boolean isAssigned() {
        return index >= 0;
    }
}
//?}
