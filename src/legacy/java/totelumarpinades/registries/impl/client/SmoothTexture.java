package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import totelumarpinades.registries.internal.Album;
import totelumarpinades.registries.internal.Backstage;

/**
 * A large image, PNG or JPG, that {@link Picture} brings without stopping the game. Always filtered, with mipmaps: what
 * the game asks about that is ignored.
 */
final class SmoothTexture extends AbstractTexture implements Album.Image {
    private static final Album<ResourceLocation> ALBUM = new Album<ResourceLocation>() {
        @Override
        protected ResourceLocation name(String id) {
            return new ResourceLocation(id);
        }

        @Override
        protected Image open(ResourceLocation name, boolean exact, int most) {
            SmoothTexture t = new SmoothTexture(name, most);
            all().loadTexture(name, t);
            return t;
        }

        @Override
        protected int memory() {
            return Picture.memory();
        }
    };

    static {
        Backstage.stage(r -> Minecraft.getMinecraft().addScheduledTask(r));
    }

    private final ResourceLocation file;
    private final Picture picture;

    private SmoothTexture(ResourceLocation file, int most) {
        this.file = file;
        IResourceManager all = Minecraft.getMinecraft().getResourceManager();
        picture = new Picture(file.toString(), () -> all.getResource(file).getInputStream(), getGlTextureId(), most);
    }

    private static TextureManager all() {
        return Minecraft.getMinecraft().getTextureManager();
    }

    // All of this, only from the thread that draws; the limit, from any.

    static ResourceLocation of(String id) {
        return ALBUM.of(id);
    }

    static ResourceLocation over(String id, boolean exact, int side) {
        return ALBUM.over(id, exact, side);
    }

    static void limit(String modId, int pixels) {
        ALBUM.limit(modId, pixels);
    }

    static void tidy() {
        ALBUM.tidy();
    }

    static void forget() {
        ALBUM.forget();
    }

    @Override
    public boolean seen() {
        return picture.seen();
    }

    @Override
    public int side() {
        return picture.side();
    }

    @Override
    public boolean missing() {
        return picture.missing();
    }

    @Override
    public long bytes() {
        return picture.bytes();
    }

    @Override
    public void want(int side) {
        picture.want(side);
    }

    @Override
    public boolean shrink() {
        return picture.shrink();
    }

    @Override
    public void leave() {
        picture.drop();
        all().deleteTexture(file);
    }

    /** The game calls this when it gets to know it and with every change of packs: {@link #forget} takes care of that. */
    @Override
    public void loadTexture(IResourceManager all) {
    }

    //? if >=1.8 {
    @Override
    public void setBlurMipmapDirect(boolean blur, boolean mipmap) {
    }
    //?}
}
