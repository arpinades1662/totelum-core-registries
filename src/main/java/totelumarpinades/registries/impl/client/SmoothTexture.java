package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.internal.Album;
import totelumarpinades.registries.internal.Backstage;

//? if >=26.4 {
/*import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureHandle;
*///?} else {
import net.minecraft.client.renderer.texture.AbstractTexture;
//?}
//? if >=26.3 {
/*import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
*///?} elif >=26.2 {
/*import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
*///?} elif >=1.21.5 {
/*import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;
*///?} else {
import com.mojang.blaze3d.platform.GlStateManager;
//?}
//? if >=1.21.6 && <26.2 {
/*import com.mojang.blaze3d.opengl.GlTextureView;
*///?}
//? if >=1.21.11 && <26.2 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import java.util.OptionalDouble;
*///?}

/**
 * A large image, PNG or JPG, that {@link Picture} brings without stopping the game. Always filtered, with mipmaps: the
 * game asks for hard pixels in the textures of the entities, and here that is ignored.
 */
//? if >=26.4 {
/*final class SmoothTexture implements TextureHandle, Album.Image {
*///?} else {
final class SmoothTexture extends AbstractTexture implements Album.Image {
//?}
    private static final Album<ResourceLocation> ALBUM = new Album<ResourceLocation>() {
        @Override
        protected ResourceLocation name(String id) {
            return Ids.of(id);
        }

        @Override
        protected Image open(ResourceLocation name, boolean exact, int most) {
            SmoothTexture t = new SmoothTexture(name, exact, most);
            //? if >=26.4 {
            /*all().registerProvider(name, new ExternalTextureProvider(t, (id, to) -> {
            }));
            *///?} else {
            all().register(name, t);
            //?}
            return t;
        }

        @Override
        protected int memory() {
            //? if >=26.2 {
            /*return DevicePicture.memory();
            *///?} else {
            return Picture.memory();
            //?}
        }
    };

    static {
        Backstage.stage(r -> Minecraft.getInstance().execute(r));
    }

    private final ResourceLocation file;
    //? if >=26.2 {
    /*private final DevicePicture picture;
    *///?} else {
    private final Picture picture;
    //?}

    private SmoothTexture(ResourceLocation file, boolean exact, int most) {
        this.file = file;
        ResourceManager all = Minecraft.getInstance().getResourceManager();
        //? if >=1.19 {
        Picture.Source source = () -> all.open(file);
        //?} else {
        /*Picture.Source source = () -> all.getResource(file).getInputStream();
        *///?}
        //? if >=26.2 {
        /*picture = new DevicePicture(file.toString(), source, most);
        *///?} elif >=1.21.5 {
        /*int number = GlStateManager._genTexture();
        picture = new Picture(file.toString(), source, number, most, exact, GlStateManager::_bindTexture);
        Held held = new Held(file.toString(), number);
        texture = held;
        //? if >=1.21.6 {
        /^textureView = new Shown(held);
        ^///?}
        //? if >=1.21.11 {
        /^sampler = filtered();
        ^///?}
        *///?} else {
        picture = new Picture(file.toString(), source, getId(), most, exact, GlStateManager::_bindTexture);
        //?}
    }

    private static TextureManager all() {
        return Minecraft.getInstance().getTextureManager();
    }

    // All of this, only from the render thread; the limit, from any.

    static ResourceLocation of(String id) {
        return ALBUM.of(id);
    }

    static ResourceLocation over(String id, boolean exact, int side) {
        return ALBUM.over(id, exact, side);
    }

    static void limit(String modId, int pixels) {
        ALBUM.limit(modId, pixels);
    }

    /** How many times one of them has begun to look different. */
    static int changes() {
        //? if >=26.2 {
        /*return DevicePicture.changes();
        *///?} else {
        return Picture.changes();
        //?}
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
        //? if >=1.20 {
        all().release(file);
        //?} else {
        /*// The game would keep this one with a number that is no longer its own.
        releaseId();
        *///?}
    }

    //? if >=26.4 {
    /*@Override
    public GpuTextureView textureView() {
        return picture.view();
    }

    @Override
    public GpuSampler sampler() {
        return DevicePicture.sampler();
    }
    *///?} elif >=26.2 {
    /*// Its own fields stay empty: which one it is changes when it gets sharper.
    @Override
    public GpuTexture getTexture() {
        return picture.texture();
    }

    @Override
    public GpuTextureView getTextureView() {
        return picture.view();
    }

    @Override
    public GpuSampler getSampler() {
        return DevicePicture.sampler();
    }
    *///?} elif >=1.21.5 {
    /*// Only what the game needs to know of a texture that it has not made: the picture sends it and says how it is filtered.
    private static final class Held extends GlTexture {
        //? if >=1.21.6 {
        /^Held(String name, int number) {
            super(USAGE_TEXTURE_BINDING, name, TextureFormat.RGBA8, 1, 1, 1, 1, number);
        }
        ^///?} else {
        Held(String name, int number) {
            super(name, TextureFormat.RGBA8, 1, 1, 1, number);
        }
        //?}

        //? if >=1.21.6 && <1.21.11 {
        /^@Override
        public void flushModeChanges(int target) {
        }
        ^///?} elif <1.21.6 {
        @Override
        public void flushModeChanges() {
        }
        //?}
    }

    //? if >=1.21.6 {
    /^// The game says which levels can be used every time it draws with it.
    private final class Shown extends GlTextureView {
        Shown(GlTexture of) {
            super(of, 0, 1);
        }

        @Override
        public int baseMipLevel() {
            return picture.base();
        }

        @Override
        public int mipLevels() {
            return picture.levels();
        }
    }
    ^///?}

    //? if >=1.21.11 {
    /^private static GpuSampler filtered;

    private static GpuSampler filtered() {
        if (filtered == null) filtered = RenderSystem.getDevice().createSampler(AddressMode.REPEAT, AddressMode.REPEAT, FilterMode.LINEAR, FilterMode.LINEAR, (int) Math.max(1, Picture.sharpness()), OptionalDouble.empty());
        return filtered;
    }
    ^///?}
    *///?}

    //? if <1.21.4 {
    /** The game calls this when it gets to know it and with every change of packs: {@link #forget} takes care of that. */
    @Override
    public void load(ResourceManager all) {
    }
    //?}

    //? if <1.21.11 {
    @Override
    public void setFilter(boolean blur, boolean mipmap) {
    }
    //?}
}
