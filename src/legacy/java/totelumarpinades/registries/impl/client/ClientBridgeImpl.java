package totelumarpinades.registries.impl.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderIronGolem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.monster.EntityIronGolem;
//? if >=1.8 {
import net.minecraft.entity.player.EnumPlayerModelParts;
//?}
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
//? if >=1.8 {
import net.minecraftforge.client.event.ModelBakeEvent;
//?}
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import totelumarpinades.registries.api.EntityRef;
import totelumarpinades.registries.api.Entry;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.client.Client;
import totelumarpinades.registries.api.client.CreatureDrawer;
import totelumarpinades.registries.api.client.HeldControl;
import totelumarpinades.registries.api.client.ItemMesh;
import totelumarpinades.registries.api.client.KeyRef;
import totelumarpinades.registries.api.client.Pixels;
import totelumarpinades.registries.api.client.Puff;
import totelumarpinades.registries.api.client.Skin;
import totelumarpinades.registries.api.client.UiScreen;
import totelumarpinades.registries.api.client.WearMesh;
import totelumarpinades.registries.impl.EntityImpl;
import totelumarpinades.registries.impl.ItemImpl;
import totelumarpinades.registries.impl.ModBlock;
import totelumarpinades.registries.impl.OldNames;
import totelumarpinades.registries.impl.PlayerImpl;
import totelumarpinades.registries.internal.ClientBridge;

import java.io.IOException;
import java.util.function.Function;

/** Client side of 1.12.2. Loaded by name from {@link ClientBridge}. */
public final class ClientBridgeImpl implements ClientBridge {
    private static Function<EntityRef, String> golem;

    private volatile boolean reloaded;
    private int ticks;
    /** The sensitivity that the player has chosen, while it is another one. */
    private float usual = Float.NaN;

    public ClientBridgeImpl() {
        MinecraftForge.EVENT_BUS.register(this);
        IResourceManager all = Minecraft.getMinecraft().getResourceManager();
        // The listeners run in the next tick, when everything has been loaded.
        if (all instanceof IReloadableResourceManager) ((IReloadableResourceManager) all).registerReloadListener(m -> reloaded = true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        //? if <1.12.2 {
        /*Strides.place();
        *///?}
        /*? if <1.8 {*//*if (e.phase == TickEvent.Phase.START) totelumarpinades.registries.impl.Network.now(net.minecraftforge.fml.relauncher.Side.CLIENT);*//*?}*/
        if (e.phase != TickEvent.Phase.END) return;
        if (reloaded) {
            reloaded = false;
            /*? if <1.8 {*//*Meshes.forget();*//*?}*/
            SmoothTexture.forget();
            Client.RESOURCES_RELOADED.fire(Runnable::run);
        }
        SmoothTexture.tidy();
        Puffs.tick();
        Beyond.tick();
        if (ticks++ % 20 == 0) Wearing.sew();
        Client.TICK.fire(Runnable::run);
        steady();
    }

    /** The game reads the mouse between the two calls of each frame. */
    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent e) {
        GameSettings s = Minecraft.getMinecraft().gameSettings;
        if (!Float.isNaN(usual)) s.mouseSensitivity = usual;
        usual = Float.NaN;
        if (e.phase == TickEvent.Phase.END) return;
        Lens.next();
        Beyond.next();
        Wearing.whole = false;
        HeldControl c = isPlaying() ? held() : null;
        float k = c == null ? 1 : Math.max(0, c.sensitivity());
        if (k == 1) return;
        usual = s.mouseSensitivity;
        // It turns as the cube of 0.6 times this, plus 0.2.
        s.mouseSensitivity = (float) ((Math.cbrt(k) * (0.6 * usual + 0.2) - 0.2) / 0.6);
    }

    @SubscribeEvent
    public void onWorldDrawn(RenderWorldLastEvent e) {
        Puffs.draw(e.getPartialTicks());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void beforePlayer(RenderPlayerEvent.Pre e) {
        Wearing.whole = true;
    }

    @SubscribeEvent
    public void afterPlayer(RenderPlayerEvent.Post e) {
        Wearing.whole = false;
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

    /** Under what the mouse carries. The game has moved everything to the corner of the inventory. */
    @SubscribeEvent
    public void onInventory(GuiContainerEvent.DrawForeground e) {
        if (!(e.getGuiContainer() instanceof GuiInventory)) return;
        int left = e.getGuiContainer().getGuiLeft(), top = e.getGuiContainer().getGuiTop();
        boolean free = Minecraft.getMinecraft().player.inventory.getItemStack().isEmpty();
        GlStateManager.pushMatrix();
        GlStateManager.translate(-left, -top, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        Client.INVENTORY.fire(p -> p.draw(new CanvasImpl(), left, top, free ? e.getMouseX() : -10000, free ? e.getMouseY() : -10000));
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.popMatrix();
    }

    @SubscribeEvent
    public void onScreenDrawn(GuiScreenEvent.DrawScreenEvent.Post e) {
        /*? if <1.12 {*//*Foregrounds.send(e.getGui(), e.getMouseX(), e.getMouseY());*//*?}*/
        CanvasImpl.late(e.getGui(), e.getMouseX(), e.getMouseY());
    }

    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        // Hidden, the game still draws it under an open screen.
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.gameSettings.hideGUI) return;
        CanvasImpl canvas = new CanvasImpl();
        Client.HUD.fire(h -> h.draw(canvas, e.getPartialTicks()));
        GlStateManager.enableDepth();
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
        if (e.getDwheel() != 0) {
            HeldControl c = isPlaying() ? held() : null;
            if (c != null && c.scroll(e.getDwheel() / 120.0)) e.setCanceled(true);
            return;
        }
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

    /** Asking LWJGL for a key that it does not know, such as the one with &lt; and &gt;, closes the game. */
    private static boolean down(KeyBinding key) {
        return GameSettings.isKeyDown(key);
    }

    /** Holding the buttons also breaks and uses: that goes through the interaction events. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent e) {
        if (!e.getWorld().isRemote || !e.isCancelable() || Client.controlOf(new ItemImpl(e.getEntityPlayer().getHeldItemMainhand())) == null) return;
        if (/*? if >=1.9 {*/e instanceof PlayerInteractEvent.RightClickBlock/*?} else {*//*e.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK*//*?}*/ && looksAtUsable()) return;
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
        /*? if >=1.8 {*/ModelBiped model = (ModelBiped) ((RenderPlayer) e.getRenderer()).getMainModel();/*?}*/
        //? if >=1.9 {
        if (e.getEntity().getPrimaryHand() == EnumHandSide.RIGHT) model.rightArmPose = ModelBiped.ArmPose.BOW_AND_ARROW;
        else model.leftArmPose = ModelBiped.ArmPose.BOW_AND_ARROW;
        //?} else if >=1.8 {
        /*model.aimedBow = true;
        *///?} else {
        /*RenderPlayer r = (RenderPlayer) e.getRenderer();
        r.modelBipedMain.aimedBow = r.modelArmor.aimedBow = r.modelArmorChestplate.aimedBow = true;
        *///?}
    }

    //? if >=1.8 {
    @SubscribeEvent
    public void onBake(ModelBakeEvent e) {
        Meshes.bake(e);
    }
    //?} else {
    /*@SubscribeEvent
    public void onFrame(net.minecraftforge.client.event.RenderItemInFrameEvent e) {
        Meshes.frame(e);
    }

    // Over the bar with the items, for a while. Only the discs of music used it.
    public static void hint(String json) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.ingameGUI != null) mc.ingameGUI.setOverlayMessage(net.minecraft.util.text.ITextComponent.Serializer.jsonToComponent(json).getFormattedText(), false);
    }
    *///?}

    @Override
    public KeyRef key(String modId, String name, String defaultKey) {
        KeyBinding key = new KeyBinding("key." + modId + "." + name, KeyNames.code(defaultKey), "key.category." + modId + ".main");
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

    @Override
    public void mesh(Entry<Object> item, ItemMesh mesh) {
        Meshes.add(item, mesh);
    }

    @Override
    public void wear(Entry<Object> item, WearMesh mesh) {
        Wearing.add(item, mesh);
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
    public void puff(Puff puff) {
        Puffs.add(puff);
    }

    @Override
    public void texture(String id, Pixels p) {
        ResourceLocation name = new ResourceLocation(id);
        Minecraft mc = Minecraft.getMinecraft();
        // If someone asked for it before it was there, it is the one that the game uses for all that is missing.
        if (mc.getTextureManager().getTexture(name) != TextureUtil.MISSING_TEXTURE) mc.getTextureManager().deleteTexture(name);
        if (p == null) return;
        DynamicTexture t = new DynamicTexture(p.width, p.height);
        System.arraycopy(p.argb, 0, t.getTextureData(), 0, p.argb.length);
        t.updateDynamicTexture();
        mc.getTextureManager().loadTexture(name, t);
    }

    @Override
    public Pixels readTexture(String id) {
        try (java.io.InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(new ResourceLocation(id)).getInputStream()) {
            return Pixels.read(in);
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
            super(/*? if >=1.8 {*/manager/*?}*/);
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
        SoundEvent sound = OldNames.sound(id);
        //? if >=1.9 {
        if (sound != null) mc.getSoundHandler().playSound(new PositionedSoundRecord(sound.getSoundName(), SoundCategory.PLAYERS, volume, pitch, false, 0,
                ISound.AttenuationType.NONE, 0, 0, 0));
        //?} else {
        /*if (sound != null) mc.getSoundHandler().playSound(new Plain(sound.getSoundName(), volume, pitch));
        *///?}
    }

    @Override
    public void soundAt(String id, double x, double y, double z, float volume, float pitch) {
        SoundEvent sound = OldNames.sound(id);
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
        /*? if <1.8 {*//*if (p != null) return new Skin(OldSkin.of(p.getLocationSkin()), false, false, false);*//*?}*/
        return /*? if >=1.8 {*/p == null ? null : new Skin(p.getLocationSkin().toString(), p.getSkinType().equals("slim"), p.isWearing(EnumPlayerModelParts.RIGHT_SLEEVE), p.isWearing(EnumPlayerModelParts.LEFT_SLEEVE))/*?} else {*//*null*//*?}*/;
    }

    @Override
    public PlayerRef player() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.player == null ? null : new PlayerImpl(mc.player);
    }
}