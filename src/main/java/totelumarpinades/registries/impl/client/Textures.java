package totelumarpinades.registries.impl.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.client.Pixels;
import totelumarpinades.registries.impl.EntityImpl;
import totelumarpinades.registries.impl.Ids;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Function;

//? if <1.19 {
/*import net.minecraft.server.packs.resources.Resource;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}

/** Textures made while playing. */
public final class Textures {
    static volatile Function<EntityRef, String> golem;

    private Textures() {
    }

    /** Null to keep the normal one. */
    public static ResourceLocation ofGolem(net.minecraft.world.entity.Entity e) {
        String id = golem == null ? null : golem.apply(new EntityImpl(e));
        return id == null ? null : Ids.of(id);
    }

    static Pixels read(String name) {
        ResourceManager all = Minecraft.getInstance().getResourceManager();
        //? if >=1.19 {
        try (InputStream in = all.open(Ids.of(name))) {
            return Pixels.read(in);
        } catch (IOException e) {
            return null;
        }
        //?} else {
        /*try (Resource r = all.getResource(Ids.of(name)); InputStream in = r.getInputStream()) {
            return Pixels.read(in);
        } catch (IOException e) {
            return null;
        }
        *///?}
    }

    static void set(String name, Pixels p) {
        ResourceLocation id = Ids.of(name);
        TextureManager all = Minecraft.getInstance().getTextureManager();
        //? if >=1.20 {
        all.release(id);
        if (p == null) return;
        //?} else {
        /*// Registering already closes the texture that was there. Releasing it first would leave its number in use.
        if (p == null) p = new Pixels(1, 1);
        *///?}
        NativeImage image = new NativeImage(p.width, p.height, false);
        for (int y = 0; y < p.height; y++) {
            for (int x = 0; x < p.width; x++) {
                int c = p.argb[y * p.width + x];
                //? if >=1.21.2 {
                /*image.setPixel(x, y, c);
                *///?} else {
                image.setPixelRGBA(x, y, c & 0xFF00FF00 | c >> 16 & 255 | (c & 255) << 16);
                //?}
            }
        }
        //? if >=26.4 {
        /*try (NativeImage once = image) {
            all.registerProvider(id, new ExternalTextureProvider(TextureResources.from2dImage(() -> name, once)));
        }
        *///?} elif >=1.21.5 {
        /*all.register(id, new DynamicTexture(() -> name, image));
        *///?} else {
        all.register(id, new DynamicTexture(image));
        //?}
    }
}