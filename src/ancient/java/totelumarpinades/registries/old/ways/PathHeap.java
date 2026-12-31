//? if <1.9 {
package totelumarpinades.registries.old.ways;

import java.util.ArrayList;
import java.util.List;

/** The places still to be looked at, the most promising one first. */
public class PathHeap {
    private final List<PathPoint> all = new ArrayList<>();

    public PathPoint addPoint(PathPoint p) {
        all.add(p);
        up(p, all.size() - 1);
        return p;
    }

    public PathPoint dequeue() {
        PathPoint first = all.get(0), last = all.remove(all.size() - 1);
        if (first != last) down(last, 0);
        first.index = -1;
        return first;
    }

    public void changeDistance(PathPoint p, float distance) {
        boolean nearer = distance < p.distanceToTarget;
        p.distanceToTarget = distance;
        if (nearer) up(p, p.index);
        else down(p, p.index);
    }

    public boolean isPathEmpty() {
        return all.isEmpty();
    }

    private void put(PathPoint p, int at) {
        all.set(at, p);
        p.index = at;
    }

    private void up(PathPoint p, int at) {
        for (; at > 0; at = (at - 1) / 2) {
            PathPoint above = all.get((at - 1) / 2);
            if (above.distanceToTarget <= p.distanceToTarget) break;
            put(above, at);
        }
        put(p, at);
    }

    private void down(PathPoint p, int at) {
        for (int next; (next = at * 2 + 1) < all.size(); at = next) {
            if (next + 1 < all.size() && all.get(next + 1).distanceToTarget < all.get(next).distanceToTarget) next++;
            if (all.get(next).distanceToTarget >= p.distanceToTarget) break;
            put(all.get(next), at);
        }
        put(p, at);
    }
}
//?}
