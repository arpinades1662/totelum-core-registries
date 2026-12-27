package totelumarpinades.registries.api.client;

/**
 * Draws the creatures of one type. Runs every frame for each visible one: it must be fast.
 *
 * @since 1.2.0
 */
@FunctionalInterface
public interface CreatureDrawer {
    interface Layers {
        /** True when the graphics card bends the meshes: then their detail costs almost nothing. */
        boolean quick();

        /** How the surface is, for the meshes drawn from now on. */
        CreatureLook look();

        /**
         * Whether this can be drawn now without stopping the game: false while the texture is being read or the mesh is
         * on its way to the graphics card. Asking is what starts it, so meanwhile draw the detail that is ready, or nothing.
         *
         * @param mesh null to ask only for the texture
         */
        default boolean ready(SkinnedMesh mesh, String texture) {
            return true;
        }

        /**
         * @param texture  for example "mymod:textures/entity/lion.jpg". PNG or JPG of any size; it is filtered and read
         *                 without stopping the game
         * @param matrices {@link SkinnedMesh#MATRIX} numbers per bone, from the mesh to blocks around the position of the
         *                 creature: x to the east, y up, z to the south. Several meshes can share them; to bend one of them
         *                 another way, give it another array
         */
        void skin(SkinnedMesh mesh, String texture, float[] matrices);

        /** Loose hair: strips with see-through edges, such as a mane or whiskers. After the skin. */
        void locks(SkinnedMesh mesh, String texture, float[] matrices);

        /**
         * A soft oval shadow on the ground. After the first one, the round shadow of the game is not drawn. It does
         * nothing far away, or if the player has turned the shadows off, or if a shader pack makes its own.
         *
         * @param x      blocks to the east of the creature
         * @param z      blocks to the south of the creature
         * @param along  half of its length
         * @param across half of its width
         * @param yaw    where its length points, in degrees, as in {@link CreatureView#bodyYaw}
         */
        void shadow(float x, float z, float along, float across, float yaw, float strength);
    }

    void draw(CreatureView creature, Layers layers);

    /**
     * The client has this creature, seen or not: called when it arrives and then every couple of seconds. It is the
     * moment to read what it will need and to ask if it is {@link Layers#ready ready}. Nothing can be drawn here.
     */
    default void expect(CreatureView creature, Layers layers) {
    }
}
