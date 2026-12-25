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
         */
        void draw(String texture, boolean glowing, java.util.function.Consumer<Brush> painter);
    }

    void draw(ItemRef stack, View view, Layers layers);
}
