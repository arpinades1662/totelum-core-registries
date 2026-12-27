package totelumarpinades.registries.api.client;

import totelumarpinades.registries.api.ItemRef;

/**
 * Draws what someone wears, with its own geometry over each part of the body, and follows its movements.
 *
 * <p>In pixels of the body, 16 per block, from the joint of the part: X to the left of the wearer, Y up, Z to the front.
 * The head takes from -4, 0, -4 to 4, 8, 4; the body, from -4, -12, -2 to 4, 0, 2; the right arm, from -3, -10, -2 to
 * 1, 2, 2 (the left one is its mirror, and both are a pixel thinner on the outside if slim); each leg, from -2, -12, -2 to 2, 0, 2.
 *
 * @since 1.2.0
 */
@FunctionalInterface
public interface WearMesh {
    enum Part { HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG }

    /** Called for every part: draw only what this item covers. Both sides of each face are seen. */
    void draw(ItemRef stack, Part part, boolean slim, ItemMesh.Layers layers);
}
