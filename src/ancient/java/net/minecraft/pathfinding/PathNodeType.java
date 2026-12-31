//? if <1.9 {
package net.minecraft.pathfinding;

public enum PathNodeType {
    BLOCKED(-1), OPEN(0), WALKABLE(0), TRAPDOOR(0), FENCE(-1), LAVA(-1), WATER(8), RAIL(0), DANGER_FIRE(8), DAMAGE_FIRE(16), DANGER_CACTUS(8), DAMAGE_CACTUS(-1),
    DANGER_OTHER(8), DAMAGE_OTHER(-1), DOOR_OPEN(0), DOOR_WOOD_CLOSED(-1), DOOR_IRON_CLOSED(-1);

    private final float priority;

    PathNodeType(float priority) {
        this.priority = priority;
    }

    public float getPriority() {
        return priority;
    }
}
//?}
