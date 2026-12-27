package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.PlayerModelPart;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.api.client.KeyRef;
import totelumarpinades.registries.api.client.Pixels;
import totelumarpinades.registries.api.client.Puff;
import totelumarpinades.registries.api.client.Skin;
import totelumarpinades.registries.api.client.UiScreen;
import totelumarpinades.registries.api.client.WearMesh;
import totelumarpinades.registries.impl.Ids;
import totelumarpinades.registries.impl.PlayerImpl;
import totelumarpinades.registries.internal.ClientBridge;

import java.util.function.Function;

/** Loaded by name from {@link ClientBridge}. */
public final class ClientBridgeImpl implements ClientBridge {
    @Override
    public KeyRef key(String modId, String name, String defaultKey) {
        return Keys.create(modId, name, defaultKey);
    }

    @Override
    public void mesh(Entry<Object> item, ItemMesh mesh) {
        Meshes.add(item, mesh);
    }

    @Override
    public void wear(Entry<Object> item, WearMesh mesh) {
        Wearing.add(item, mesh);
    }

    @Override
    public void texture(String id, Pixels pixels) {
        Textures.set(id, pixels);
    }

    @Override
    public Pixels readTexture(String id) {
        return Textures.read(id);
    }

    @Override
    public void golemTexture(Function<EntityRef, String> texture) {
        Textures.golem = texture;
    }

    @Override
    public void creature(Entry<Object> type, CreatureDrawer drawer) {
        Creatures.add(type, drawer);
    }

    @Override
    public void textureLimit(String modId, int pixels) {
        SmoothTexture.limit(modId, pixels);
    }

    @Override
    public String translate(String key, Object... args) {
        return I18n.get(key, args);
    }

    @Override
    public boolean attackDown() {
        return Minecraft.getInstance().options.keyAttack.isDown();
    }

    @Override
    public boolean useDown() {
        return Minecraft.getInstance().options.keyUse.isDown();
    }

    @Override
    public void turn(float yaw, float pitch) {
        // The game counts mouse movement, at 0.15 degrees each.
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.turn(yaw / 0.15, pitch / 0.15);
    }

    @Override
    public void sound(String id, float volume, float pitch) {
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", id);
        if (sound == null) return;
        //? if >=26.4 {
        /*Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(sound), pitch, volume));
        *///?} else {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
        //?}
    }

    @Override
    public void soundAt(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = (SoundEvent) Ids.find("minecraft:sound_event", id);
        if (sound == null || Minecraft.getInstance().level == null) return;
        Minecraft.getInstance().level.playLocalSound(x, y, z, sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    @Override
    public void puff(Puff puff) {
        Puffs.add(puff);
    }

    @Override
    public void open(UiScreen screen) {
        Screen next = screen == null ? null : new HostScreen(screen);
        //? if >=26.2 {
        /*Minecraft.getInstance().gui.setScreen(next);
        *///?} else {
        Minecraft.getInstance().setScreen(next);
        //?}
    }

    @Override
    public boolean isPlaying() {
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        /*return mc.player != null && mc.gui.screen() == null;
        *///?} else {
        return mc.player != null && mc.screen == null;
        //?}
    }

    @Override
    public boolean posesArms() {
        return true;
    }

    @Override
    public Skin skin() {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null) return null;
        //? if >=1.21.9 {
        /*String texture = p.getSkin().body().texturePath().toString();
        boolean slim = p.getSkin().model().name().equals("SLIM");
        *///?} elif >=1.20.2 {
        /*String texture = p.getSkin().texture().toString();
        boolean slim = p.getSkin().model().name().equals("SLIM");
        *///?} else {
        String texture = p.getSkinTextureLocation().toString();
        boolean slim = p.getModelName().equals("slim");
        //?}
        return new Skin(texture, slim, p.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), p.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
    }

    @Override
    public PlayerRef player() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? null : new PlayerImpl(mc.player);
    }
}