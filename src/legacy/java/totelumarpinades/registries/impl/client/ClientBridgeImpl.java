package totelumarpinades.registries.impl.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.client.Client;
import totelumarpinades.registries.api.client.HeldControl;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.api.client.KeyRef;
import totelumarpinades.registries.api.client.Pixels;
import totelumarpinades.registries.api.client.Skin;
import totelumarpinades.registries.api.client.UiScreen;
import totelumarpinades.registries.impl.EntityImpl;
import totelumarpinades.registries.impl.ItemImpl;
import totelumarpinades.registries.impl.ModBlock;
import totelumarpinades.registries.impl.PlayerImpl;
import totelumarpinades.registries.internal.ClientBridge;

import java.io.IOException;
import java.util.Locale;
import java.util.function.Function;

/** Client side of 1.12.2. Loaded by name from {@link ClientBridge}. */
public final class ClientBridgeImpl implements ClientBridge {
    private static Function<EntityRef, String> golem;

    public ClientBridgeImpl() {
        MinecraftForge.EVENT_BUS.register(this);
        IResourceManager all = Minecraft.getMinecraft().getResourceManager();
        if (all instanceof IReloadableResourceManager) ((IReloadableResourceManager) all).registerReloadListener(m -> Client.RESOURCES_RELOADED.fire(Runnable::run));
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Client.TICK.fire(Runnable::run);
        steady();
    }

    /** Less sway of the view and the hand when the item asks for it. The game smooths it until the next tick. */
    private static void steady() {
        HeldControl c = held();
        float b = c == null ? 1 : Math.max(0, Math.min(1, c.bobbing()));
        if (b >= 1) return;
        EntityPlayerSP p = Minecraft.getMinecraft().player;
        p.cameraYaw *= b;
        p.cameraPitch *= b;
        p.renderArmPitch += (p.rotationPitch - p.renderArmPitch) * (1 - b);
        p.renderArmYaw += (p.rotationYaw - p.renderArmYaw) * (1 - b);
    }

    /** The game runs only with the key almost fully forward. */
    @SubscribeEvent
    public void onMove(InputUpdateEvent e) {
        HeldControl c = held();
        HeldControl.Movement m = c == null ? HeldControl.Movement.FREE : c.movement();
        if (m == HeldControl.Movement.FREE) return;
        float most = m == HeldControl.Movement.STILL ? 0 : 0.79F;
        e.getMovementInput().moveForward = Math.max(-1, Math.min(most, m == HeldControl.Movement.STILL ? 0 : e.getMovementInput().moveForward));
        if (m == HeldControl.Movement.STILL) e.getMovementInput().moveStrafe = 0;
        if (e.getEntityPlayer().isSprinting()) e.getEntityPlayer().setSprinting(false);
    }
    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || Minecraft.getMinecraft().player == null) return;
        CanvasImpl canvas = new CanvasImpl();
        Client.HUD.fire(h -> h.draw(canvas, e.getPartialTicks()));
    }

    private static HeldControl held() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.player == null ? null : Client.controlOf(new ItemImpl(mc.player.getHeldItemMainhand()));
    }

    /** Tables and the like open even with one of these items in the hand. */
    private static boolean looksAtUsable() {
        Minecraft mc = Minecraft.getMinecraft();
        RayTraceResult h = mc.objectMouseOver;
        if (mc.world == null || h == null || h.typeOfHit != RayTraceResult.Type.BLOCK) return false;
        Block b = mc.world.getBlockState(h.getBlockPos()).getBlock();
        return b instanceof ModBlock && ((ModBlock) b).isUsable();
    }

    /** Forge asks before the game counts the click. The button is then read directly: see {@link #down}. */
    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        GameSettings s = Minecraft.getMinecraft().gameSettings;
        int code = e.getButton() - 100;
        if (e.getButton() < 0 || code != s.keyBindAttack.getKeyCode() && code != s.keyBindUseItem.getKeyCode()) return;
        if (!e.isButtonstate() || held() == null || code == s.keyBindUseItem.getKeyCode() && looksAtUsable()) return;
        e.setCanceled(true);
    }

    /** The same with the actions on the keyboard: Forge calls this between reading the key and using it. */
    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (held() == null) return;
        GameSettings s = Minecraft.getMinecraft().gameSettings;
        silence(s.keyBindAttack);
        if (!looksAtUsable()) silence(s.keyBindUseItem);
    }

    private static void silence(KeyBinding key) {
        if (key.getKeyCode() < 0) return;
        KeyBinding.setKeyBindState(key.getKeyCode(), false);
        while (key.isPressed()) ;
    }

    private static boolean down(KeyBinding key) {
        int code = key.getKeyCode();
        if (code == 0) return false;
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    /** Holding the buttons also breaks and uses: that goes through the interaction events. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent e) {
        if (!e.getWorld().isRemote || !e.isCancelable() || Client.controlOf(new ItemImpl(e.getEntityPlayer().getHeldItemMainhand())) == null) return;
        if (e instanceof PlayerInteractEvent.RightClickBlock && looksAtUsable()) return;
        e.setCanceled(true);
        e.setCancellationResult(EnumActionResult.FAIL);
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent e) {
        HeldControl c = held();
        if (c != null) e.setNewfov(c.zoom());
    }

    @SubscribeEvent
    public void onCrosshair(RenderGameOverlayEvent.Pre e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        HeldControl c = held();
        if (c != null && c.hidesCrosshair()) e.setCanceled(true);
    }

    @SubscribeEvent
    public void onPose(RenderLivingEvent.Pre<?> e) {
        if (!(e.getRenderer() instanceof RenderPlayer) || Client.controlOf(new ItemImpl(e.getEntity().getHeldItemMainhand())) == null) return;
        ModelBiped model = ((RenderPlayer) e.getRenderer()).getMainModel();
        if (e.getEntity().getPrimaryHand() == EnumHandSide.RIGHT) model.rightArmPose = ModelBiped.ArmPose.BOW_AND_ARROW;
        else model.leftArmPose = ModelBiped.ArmPose.BOW_AND_ARROW;
    }

    @SubscribeEvent
    public void onBake(ModelBakeEvent e) {
        Meshes.bake(e);
    }

    @Override
    public KeyRef key(String modId, String name, String defaultKey) {
        KeyBinding key = new KeyBinding("key." + modId + "." + name, code(defaultKey), "key.category." + modId + ".main");
        ClientRegistry.registerKeyBinding(key);
        return new KeyRef() {
            @Override
            public boolean isDown() {
                return key.isKeyDown();
            }

            @Override
            public boolean wasPressed() {
                return key.isPressed();
            }

            @Override
            public String boundTo() {
                return GameSettings.getKeyDisplayString(key.getKeyCode());
            }
        };
    }

    private static int code(String name) {
        switch (name) {
            case "left.alt": return Keyboard.KEY_LMENU;
            case "right.alt": return Keyboard.KEY_RMENU;
            case "left.shift": return Keyboard.KEY_LSHIFT;
            case "left.control": return Keyboard.KEY_LCONTROL;
            default: return Keyboard.getKeyIndex(name.toUpperCase(Locale.ROOT));
        }
    }

    @Override
    public void mesh(Entry<Object> item, ItemMesh mesh) {
        Meshes.add(item, mesh);
    }

    @Override
    public void texture(String id, Pixels p) {
        ResourceLocation name = new ResourceLocation(id);
        Minecraft mc = Minecraft.getMinecraft();
        mc.getTextureManager().deleteTexture(name);
        if (p == null) return;
        DynamicTexture t = new DynamicTexture(p.width, p.height);
        System.arraycopy(p.argb, 0, t.getTextureData(), 0, p.argb.length);
        t.updateDynamicTexture();
        mc.getTextureManager().loadTexture(name, t);
    }

    @Override
    public Pixels readTexture(String id) {
        try (IResource r = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(id))) {
            return Pixels.read(r.getInputStream());
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public void golemTexture(Function<EntityRef, String> texture) {
        if (golem == null) RenderingRegistry.registerEntityRenderingHandler(EntityIronGolem.class, Golem::new);
        golem = texture;
    }

    private static final class Golem extends RenderIronGolem {
        Golem(RenderManager manager) {
            super(manager);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityIronGolem e) {
            String id = golem.apply(new EntityImpl(e));
            return id == null ? super.getEntityTexture(e) : new ResourceLocation(id);
        }
    }

    @Override
    public String translate(String key, Object... args) {
        return text(key, args);
    }

    /** The names of blocks and items have other keys in 1.12.2. */
    static String text(String key, Object... args) {
        if (!I18n.hasKey(key)) {
            String old = key.startsWith("block.") ? "tile." + key.substring(6) + ".name" : key.startsWith("item.") ? key + ".name" : key;
            if (I18n.hasKey(old)) return I18n.format(old, args);
        }
        return I18n.format(key, args);
    }

    @Override
    public boolean attackDown() {
        return down(Minecraft.getMinecraft().gameSettings.keyBindAttack);
    }

    @Override
    public boolean useDown() {
        return down(Minecraft.getMinecraft().gameSettings.keyBindUseItem);
    }

    @Override
    public void turn(float yaw, float pitch) {
        if (Minecraft.getMinecraft().player != null) Minecraft.getMinecraft().player.turn(yaw / 0.15F, -pitch / 0.15F);
    }

    @Override
    public void sound(String id, float volume, float pitch) {
        Minecraft mc = Minecraft.getMinecraft();
        SoundEvent sound = SoundEvent.REGISTRY.getObject(new ResourceLocation(id));
        if (sound != null) mc.getSoundHandler().playSound(new PositionedSoundRecord(sound.getSoundName(), SoundCategory.PLAYERS, volume, pitch, false, 0,
                ISound.AttenuationType.NONE, 0, 0, 0));
    }

    @Override
    public void soundAt(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = SoundEvent.REGISTRY.getObject(new ResourceLocation(id));
        if (sound != null && Minecraft.getMinecraft().world != null) Minecraft.getMinecraft().world.playSound(x, y, z, sound, SoundCategory.PLAYERS, volume, pitch, false);
    }

    @Override
    public void open(UiScreen screen) {
        Minecraft.getMinecraft().displayGuiScreen(screen == null ? null : new HostScreen(screen));
    }

    @Override
    public boolean isPlaying() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.player != null && mc.currentScreen == null;
    }

    @Override
    public boolean posesArms() {
        return false;
    }

    @Override
    public Skin skin() {
        EntityPlayerSP p = Minecraft.getMinecraft().player;
        return p == null ? null : new Skin(p.getLocationSkin().toString(), p.getSkinType().equals("slim"), p.isWearing(EnumPlayerModelParts.RIGHT_SLEEVE), p.isWearing(EnumPlayerModelParts.LEFT_SLEEVE));
    }

    @Override
    public PlayerRef player() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.player == null ? null : new PlayerImpl(mc.player);
    }
}