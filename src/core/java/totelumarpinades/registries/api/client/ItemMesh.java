package totelumarpinades.registries.api.client;

import totelumarpinades.registries.api.ItemRef;

/** Draws an item with its own geometry instead of a JSON model. */
@FunctionalInterface
public interface ItemMesh {
    /** Where the item is being drawn. */
    enum View { FIRST_PERSON_RIGHT, FIRST_PERSON_LEFT, THIRD_PERSON_RIGHT, THIRD_PERSON_LEFT, GUI, GROUND, FIXED, HEAD, OTHER;
        public boolean isFirstPerson() {
            return this == FIRST_PERSON_RIGHT || this == FIRST_PERSON_LEFT;
        }
    }

    /** Hands out one brush per texture. */
    @FunctionalInterface
    interface Layers {
        /**
         * @param texture for example "mymod:textures/item/rifle.png"
         * @param glowing drawn at full brightness and with soft transparency, for sights and lasers
         * @param painter it may be called later in the same frame: whatever it uses has to stay as it was
         */
        void draw(String texture, boolean glowing, java.util.function.Consumer<Brush> painter);

        /** For hair, leaves and whatever is seen from both sides of its faces. @since 1.2.0 */
        default void drawBothSides(String texture, java.util.function.Consumer<Brush> painter) {
            draw(texture, false, painter);
        }

        /** Blocks to the camera, to choose how much detail to draw. 0 in the inventory, in the own hands and where it is not known. @since 1.2.0 */
        default float distance() {
            return 0;
        }
    }

    void draw(ItemRef stack, View view, Layers layers);
}
