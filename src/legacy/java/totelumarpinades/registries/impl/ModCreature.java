package totelumarpinades.registries.impl;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.logging.log4j.LogManager;
import totelumarpinades.registries.api.ByteReader;
import totelumarpinades.registries.api.ByteWriter;
import totelumarpinades.registries.api.CreatureMind;
import totelumarpinades.registries.api.CreatureRef;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.Totelum;
import totelumarpinades.registries.internal.LoadedPath;

import java.util.function.Consumer;

/**
 * The body of every creature made with {@link CreatureSpec}. The game moves nothing by itself: only the mind gives orders.
 * Open only for {@link CreatureTypes}, which makes a child of it for each type.
 */
public class ModCreature extends EntityLiving {
    private static final DataParameter<Float> SIZE = EntityDataManager.createKey(ModCreature.class, DataSerializers.FLOAT);
    @SuppressWarnings("unchecked")
    private static final DataParameter<Integer>[] SLOTS = new DataParameter[CreatureRef.SLOTS];

    static {
        for (int i = 0; i < SLOTS.length; i++) SLOTS[i] = EntityDataManager.createKey(ModCreature.class, DataSerializers.VARINT);
    }

    /** On a client, what to do with each one around, seen or not: when it arrives and every couple of seconds. */
    public static Consumer<ModCreature> seen = e -> {
    };
    /** What the client remembers about it, for its drawer. */
    public final Object[] memory = new Object[1];
    final CreatureBody body = new CreatureBody(this);
    // Without a value: the parent asks for it before the fields get theirs, and would lose it.
    private CreatureSpec spec;
    private CreatureMind mind;
    private byte[] saved;

    float heading;
    double speed;
    double climb;
    boolean ordered;
    double jump;
    boolean stopped;
    // Speed that others gave it, in blocks per tick. It fades apart from its own.
    private double pushedX;
    private double pushedZ;
    private double ownX;
    private double ownZ;
    // How deep it is, from its feet up. Negative out of the water.
    private double water = -1;
    private double lava = -1;
    // Where the mind points the head, kept while the game turns it its own way.
    private boolean looked;
    private float headYaw;
    private float headPitch;
    // On a client, what the head still has to turn.
    private float headAim;
    private int headSteps;
    private boolean breathing;

    public ModCreature(World world) {
        super(world);
        stepHeight = spec().step();
        measure();
    }

    public CreatureSpec spec() {
        if (spec == null) spec = CreatureTypes.spec(getClass());
        return spec;
    }

    private boolean dying() {
        return getHealth() <= 0;
    }

    // ------------------------------------------------------------- data

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(SIZE, 1f);
        for (DataParameter<Integer> s : SLOTS) dataManager.register(s, 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        CreatureSpec s = spec();
        getAttributeMap().registerAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(s.damage());
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(s.health());
        getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(s.armor());
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(s.steadiness());
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.25);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48);
    }

    public int slot(int n) {
        return dataManager.get(SLOTS[n]);
    }

    void slot(int n, int value) {
        dataManager.set(SLOTS[n], value);
    }

    public float size() {
        return dataManager.get(SIZE);
    }

    void resize(float size) {
        if (!(size > 0) || Float.isInfinite(size)) return;
        dataManager.set(SIZE, size);
        measure();
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (SIZE.equals(key)) measure();
    }

    /** Lying dead it is lower. When something grows, the game moves it to one side: here it stays where it is. */
    private void measure() {
        CreatureSpec s = spec();
        width = s.width() * size();
        height = s.height() * size() * (dying() ? 0.45f : 1);
        double half = width / 2;
        setEntityBoundingBox(new AxisAlignedBB(posX - half, posY, posZ - half, posX + half, posY + height, posZ + half));
        // How far from its place the game expects that something can be hit.
        World.MAX_ENTITY_RADIUS = Math.max(World.MAX_ENTITY_RADIUS, Math.max(half, height));
    }

    @Override
    public float getEyeHeight() {
        return spec().eyeHeight() * height / spec().height();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setFloat("TotelumSize", size());
        for (int i = 0; i < SLOTS.length; i++) tag.setInteger("TotelumSlot" + i, slot(i));
        tag.setByteArray("TotelumMind", thoughts());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (!tag.hasKey("TotelumSize")) return;
        for (int i = 0; i < SLOTS.length; i++) slot(i, tag.getInteger("TotelumSlot" + i));
        saved = tag.getByteArray("TotelumMind");
        resize(tag.getFloat("TotelumSize"));
    }

    /** What its mind wants to keep. */
    private byte[] thoughts() {
        // It may be saved before its first tick: without this, what was decided for it would be lost.
        if (mind == null && saved == null && !world.isRemote) mind();
        if (mind == null) return saved != null ? saved : new byte[0];
        ByteWriter out = new ByteWriter();
        try {
            mind.save(out);
        } catch (RuntimeException e) {
            // Without this, the game would lose the whole creature.
            LogManager.getLogger(Totelum.ID).error("The mind of {} cannot be saved; it will start again", this, e);
            return new byte[0];
        }
        return out.toByteArray();
    }

    // ------------------------------------------------------------- mind

    CreatureMind mind() {
        if (mind == null && !world.isRemote) {
            boolean corpse = dying();
            mind = spec().birth().create(body);
            if (saved != null && saved.length > 0) {
                try {
                    mind.load(new ByteReader(saved));
                } catch (RuntimeException e) {
                    LogManager.getLogger(Totelum.ID).error("The saved mind of {} is broken; it starts again", this, e);
                    mind = spec().birth().create(body);
                }
            }
            saved = null;
            // Whatever it does when it loads, a body does not come back to life.
            if (corpse) {
                setHealth(0);
                dead = true;
            }
        }
        return mind;
    }

    @Override
    protected void updateAITasks() {
        ordered = false;
        speed = 0;
        climb = 0;
        mind().tick();
        // The next thing the game does is to straighten the head: travel() turns it back.
        looked = true;
        headYaw = rotationYawHead;
        headPitch = rotationPitch;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote && ticksExisted % 40 == 1) seen.accept(this);
    }

    @Override
    public void onLivingUpdate() {
        if (headSteps > 0) rotationYawHead += MathHelper.wrapDegrees(headAim - rotationYawHead) / headSteps--;
        super.onLivingUpdate();
        // The body looks where it is turned, without the turns that the game makes up from its movement.
        renderYawOffset = rotationYaw;
    }

    @Override
    protected float updateDistance(float yaw, float distance) {
        renderYawOffset = rotationYaw;
        return distance;
    }

    /** The clients hear about the head apart from the rest: without steps of its own it would go by jerks. */
    @Override
    public void setRotationYawHead(float yaw) {
        if (world.isRemote && isAddedToWorld()) {
            headAim = yaw;
            headSteps = 3;
        } else {
            super.setRotationYawHead(yaw);
        }
    }

    /** It arrives already turned: otherwise its first frame would come from the south. */
    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!world.isRemote) return;
        renderYawOffset = prevRenderYawOffset = prevRotationYaw = rotationYaw;
        prevRotationYawHead = rotationYawHead;
        prevRotationPitch = rotationPitch;
    }

    // --------------------------------------------------------- movement

    @Override
    public void travel(float strafe, float up, float forward) {
        // The server moves it; the clients only follow.
        if (world.isRemote) return;
        // With NoAI nobody gives it orders, and the last one does not count.
        if (isAIDisabled()) {
            speed = climb = jump = 0;
            pushedX = pushedZ = ownX = ownZ = 0;
            motionX = motionY = motionZ = 0;
            return;
        }
        if (looked) {
            looked = false;
            rotationYawHead = headYaw;
            rotationPitch = headPitch;
        }
        // Dead, it lets go of whatever it held on to.
        if (noClip && dying()) noClip = false;
        if (noClip) {
            holds();
            return;
        }
        CreatureSpec s = spec();
        // What others added since the last tick: blows, currents, explosions.
        pushedX += motionX - ownX;
        pushedZ += motionZ - ownZ;
        boolean wet = isInWater() || isInLava(), swims = s.medium() != CreatureSpec.Medium.LAND && (wet || climb != 0);
        double keep = onGround ? 0.55 : wet ? 0.8 : 0.95, v = speed / 20, r = Math.toRadians(heading), y = motionY;
        if (wet && s.medium() == CreatureSpec.Medium.LAND) v = Math.min(v, 0.085);
        if (swims) {
            // The dead sink slowly.
            y = dying() ? Math.max(y - 0.004, -0.04) : climb / 20;
        } else if (wet) {
            // Land animals float with the back out of the water.
            double deep = Math.max(0, water) / Math.max(0.1, height);
            y = y * 0.75 + (deep > 0.62 ? 0.045 : deep > 0.5 ? 0.008 : -0.012);
        } else {
            y = (y - 0.08) * 0.98;
        }
        if (jump > 0) {
            if (onGround || wet) y = Math.sqrt(2 * 0.08 * jump) * 1.06;
            jump = 0;
        }
        pushedX *= keep;
        pushedZ *= keep;
        if (pushedX * pushedX + pushedZ * pushedZ < 1e-5) pushedX = pushedZ = 0;
        double wantX = -Math.sin(r) * v + pushedX, wantZ = Math.cos(r) * v + pushedZ;
        motionX = wantX;
        motionY = y;
        motionZ = wantZ;
        // Afloat against the bank it climbs out, as if it were standing.
        if (wet && s.medium() != CreatureSpec.Medium.WATER && collidedHorizontally) onGround = true;
        // Banks are as high as a block: out of the water it climbs them, however short its legs are.
        stepHeight = isInWater() && s.medium() == CreatureSpec.Medium.AMPHIBIOUS ? Math.max(1.05f, s.step()) : s.step();
        double x0 = posX, z0 = posZ;
        move(MoverType.SELF, wantX, y, wantZ);
        double dx = posX - x0, dz = posZ - z0, moved = dx * dx + dz * dz, asked = Math.sqrt(wantX * wantX + wantZ * wantZ);
        stopped = asked > 0.02 && Math.sqrt(moved) < asked * 0.4;
        // While this is on, the clients see the ground fly up under its feet.
        boolean runs = onGround && moved > 0.06;
        if (runs != isSprinting()) setFlag(3, runs);
        ownX = motionX = wantX;
        ownZ = motionZ = wantZ;
        if (isInWater() || s.medium() == CreatureSpec.Medium.AIR || s.medium() == CreatureSpec.Medium.WATER) fallDistance = 0;
    }

    /** A ghost: it goes just where it is told, and what others push it does not count. */
    private void holds() {
        double v = speed / 20, r = Math.toRadians(heading);
        ownX = motionX = -Math.sin(r) * v;
        motionY = climb / 20;
        ownZ = motionZ = Math.cos(r) * v;
        pushedX = pushedZ = 0;
        jump = 0;
        stopped = false;
        fallDistance = 0;
        setPosition(posX + motionX, posY + motionY, posZ + motionZ);
        // It has something to hold on to: it is not falling.
        onGround = true;
        if (isSprinting()) setFlag(3, false);
    }

    /** The game only looks for water around the middle of the body, and never finds it with the low ones. */
    @Override
    public boolean handleWaterMovement() {
        wade();
        if (water < 0) return inWater = false;
        if (!inWater && !firstUpdate) doWaterSplashEffect();
        fallDistance = 0;
        extinguish();
        return inWater = true;
    }

    private void wade() {
        water = lava = -1;
        AxisAlignedBB b = getEntityBoundingBox().shrink(0.001);
        BlockPos from = new BlockPos(b.minX, b.minY, b.minZ), to = new BlockPos(b.maxX, b.maxY, b.maxZ);
        if (!world.isAreaLoaded(from, to, false)) return;
        Vec3d flow = Vec3d.ZERO;
        for (BlockPos p : BlockPos.getAllInBoxMutable(from, to)) {
            IBlockState s = world.getBlockState(p);
            Material m = s.getMaterial();
            if (m != Material.WATER && m != Material.LAVA) continue;
            double deep = p.getY() + (world.getBlockState(p.up()).getMaterial() == m ? 1 : full(s, p)) - b.minY;
            if (deep < 0) continue;
            if (m == Material.LAVA) {
                lava = Math.max(lava, deep);
            } else {
                water = Math.max(water, deep);
                if (isPushedByWater()) flow = s.getBlock().modifyAcceleration(world, p.toImmutable(), this, flow);
            }
        }
        if (flow.lengthSquared() == 0) return;
        flow = flow.normalize();
        motionX += flow.x * 0.014;
        motionY += flow.y * 0.014;
        motionZ += flow.z * 0.014;
    }

    /** How much of its block a liquid fills. */
    private double full(IBlockState s, BlockPos p) {
        Block b = s.getBlock();
        if (b instanceof BlockLiquid) return 1 - BlockLiquid.getLiquidHeightPercent(s.getValue(BlockLiquid.LEVEL));
        return b instanceof IFluidBlock ? Math.abs(((IFluidBlock) b).getFilledPercentage(world, p.toImmutable())) : 1;
    }

    @Override
    public boolean isInLava() {
        return lava >= 0;
    }

    /** How long it holds its breath is up to its mind. */
    @Override
    protected int decreaseAirSupply(int air) {
        CreatureSpec.Medium m = spec().medium();
        return m == CreatureSpec.Medium.WATER || m == CreatureSpec.Medium.AMPHIBIOUS ? air : super.decreaseAirSupply(air);
    }

    @Override
    public void onEntityUpdate() {
        breathing = true;
        super.onEntityUpdate();
        breathing = false;
    }

    /** Out of the water, 1.12.2 fills it at once; the later versions, little by little. */
    @Override
    public void setAir(int air) {
        int had = getAir();
        super.setAir(breathing && air == 300 ? had < 300 ? Math.min(300, had + 4) : had : air);
    }

    /** Those who live in the water are not carried away by it. */
    @Override
    public boolean isPushedByWater() {
        return spec().medium() != CreatureSpec.Medium.WATER && super.isPushedByWater();
    }

    void order(float heading, double speed, double climb) {
        if (!EntityImpl.real(heading, speed, climb)) return;
        this.heading = heading;
        this.speed = speed;
        this.climb = climb;
        ordered = true;
    }

    void jump(double height) {
        if (EntityImpl.real(height, 0, 0)) jump = height;
    }

    /** Someone has it: it is there, and what it was doing does not count. */
    void held(double x, double y, double z) {
        setPosition(x, y, z);
        pushedX = pushedZ = ownX = ownZ = 0;
        motionX = motionY = motionZ = 0;
    }

    void shove(double x, double y, double z) {
        if (EntityImpl.real(x, y, z)) addVelocity(x / 20, y / 20, z / 20);
    }

    double[] path(double x, double y, double z, float range) {
        if (!new WorldImpl(world).isLoaded(x, z) || !onGround && !isInWater() && !isInLava() && !isRiding()) return null;
        return Ways.find(this, x, y, z, range);
    }

    /** Without loading what is in between, nor looking farther than the later versions. */
    @Override
    public boolean canEntityBeSeen(Entity other) {
        return getDistanceSq(other) <= 128 * 128 && LoadedPath.fraction(posX, posZ, other.posX, other.posZ, (x, z) -> world.isBlockLoaded(new BlockPos(x * 16, 64, z * 16), false)) >= 1
                && super.canEntityBeSeen(other);
    }

    // ----------------------------------------------------- blows and end

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        float left = world.isRemote || isEntityInvulnerable(source) ? amount : felt(source, amount);
        return (left > 0 || amount <= 0) && super.attackEntityFrom(source, left);
    }

    /** What its mind leaves of a blow. */
    private float felt(DamageSource source, float amount) {
        // Nobody escapes from /kill and from falling out of the world. Right after a blow, the game ignores the weaker ones.
        if (!isEntityAlive() || EntityHooks.absolute(source) || hurtResistantTime > 10 && amount <= lastDamage) return amount;
        return mind().hurt(EntityHooks.hit(source), amount);
    }

    /** In 1.12.2 the steady ones take it all or nothing, by luck; later they take their share. */
    @Override
    public void knockBack(Entity by, float strength, double x, double z) {
        LivingKnockBackEvent e = ForgeHooks.onLivingKnockBack(this, by, strength, x, z);
        double k = e.getStrength() * (1 - getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).getAttributeValue());
        if (e.isCanceled() || k <= 0) return;
        isAirBorne = true;
        Vec3d way = new Vec3d(e.getRatioX(), 0, e.getRatioZ()).normalize();
        motionX = motionX / 2 - way.x * k;
        motionZ = motionZ / 2 - way.z * k;
        if (onGround) motionY = Math.min(0.4, motionY / 2 + k);
    }

    @Override
    public void onDeath(DamageSource source) {
        boolean first = !dead;
        super.onDeath(source);
        if (!first || !dead || world.isRemote) return;
        // It falls with the speed it had, and soon stops.
        pushedX = ownX;
        pushedZ = ownZ;
        speed = climb = jump = 0;
        mind().died(EntityImpl.orNull(source.getTrueSource()));
        // With /kill, or out of the world, the body does not stay. The game saves how long it has been dead.
        if (EntityHooks.absolute(source)) deathTime = Math.max(0, mind().lies() - 20);
    }

    /** The command also clears a body, if it is given its UUID: selectors do not see the dead. */
    @Override
    public void onKillCommand() {
        if (dying()) setDead();
        else super.onKillCommand();
    }

    @Override
    protected void onDeathUpdate() {
        if (preventEntitySpawning) {
            preventEntitySpawning = false;
            measure();
        }
        ++deathTime;
        if (!world.isRemote && deathTime >= mind().lies() && !isDead) setDead();
    }

    /** The later versions look for it by themselves in this place. */
    @Override
    protected ResourceLocation getLootTable() {
        String place = "entities/" + spec().name();
        boolean made = ModCreature.class.getResource("/assets/" + spec().modId() + "/loot_tables/" + place + ".json") != null;
        return made ? new ResourceLocation(spec().modId(), place) : null;
    }

    @Override
    protected boolean processInteract(EntityPlayer player, EnumHand hand) {
        if (hand != EnumHand.MAIN_HAND || dying()) return false;
        PlayerImpl p = new PlayerImpl(player);
        return world.isRemote ? spec().takes().test(p.mainHand().id()) : mind().use(p);
    }

    @Override
    public EnumActionResult applyPlayerInteraction(EntityPlayer player, Vec3d where, EnumHand hand) {
        if (!dying() || hand != EnumHand.MAIN_HAND || world.isRemote || player.isSpectator()) return super.applyPlayerInteraction(player, where, hand);
        return mind().useBody(new PlayerImpl(player)) ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }

    // ------------------------------------------------- how it is called

    @Override
    public String getName() {
        return hasCustomName() ? getCustomNameTag() : I18n.translateToLocal(title());
    }

    /** The game would send it in the language of the server. */
    @Override
    public ITextComponent getDisplayName() {
        if (hasCustomName()) return super.getDisplayName();
        ITextComponent name = new TextComponentTranslation(title());
        name.getStyle().setHoverEvent(getHoverEvent()).setInsertion(getCachedUniqueIdString());
        return name;
    }

    private String title() {
        return "entity." + spec().modId() + "." + spec().name();
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return !forSpawnCount && type == (spec().medium() == CreatureSpec.Medium.WATER ? EnumCreatureType.WATER_CREATURE : EnumCreatureType.CREATURE);
    }

    // ------------------------------------------------- what it never does

    @Override
    protected void despawnEntity() {
        idleTime = 0;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean isNoDespawnRequired() {
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
    }

    @Override
    public boolean canBeLeashedTo(EntityPlayer player) {
        return false;
    }

    /** Boats and carts pick up whatever touches them. */
    @Override
    protected boolean canBeRidden(Entity vehicle) {
        return false;
    }

    /** Whoever keeps count of them expects to find them in their world. The portals only ask this. */
    @Override
    public boolean isNonBoss() {
        return false;
    }

    /** The game hides the small ones much nearer than where the players receive them. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        double far = spec().tracking() * getRenderDistanceWeight();
        return distance < far * far;
    }

    /** Where some of it can be seen: more than its body takes. */
    public AxisAlignedBB sight() {
        double r = spec().viewRadius() * size(), down = spec().medium() == CreatureSpec.Medium.LAND ? 0.5 : r;
        return new AxisAlignedBB(posX - r, posY - down, posZ - r, posX + r, posY + Math.max(r, height), posZ + r);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return sight();
    }

    /** Water takes three levels of the light of the sky per block, and a whale would be a black shape: here it takes much less. */
    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender() {
        int light = super.getBrightnessForRender(), deep = 0;
        if (!isInWater()) return light;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(new BlockPos(posX, posY + getEyeHeight(), posZ));
        while (deep < 60 && world.getBlockState(p).getMaterial() == Material.WATER) {
            p.move(EnumFacing.UP);
            deep++;
        }
        int sky = Math.round(world.getLightFor(EnumSkyBlock.SKY, p) - deep * 0.22f);
        return Math.max(light >> 20, sky) << 20 | light & 0xFFFF;
    }

    private static double weight(Entity e) {
        if (e instanceof ModCreature) return ((ModCreature) e).spec().weight() * Math.pow(((ModCreature) e).size(), 3);
        return e instanceof EntityPlayer ? 80 : e.width * e.width * e.height * 270;
    }

    /** Like in the game, but each one moves according to what the other weighs. */
    @Override
    public void applyEntityCollision(Entity other) {
        if (isRidingSameEntity(other) || other.noClip || noClip) return;
        double dx = other.posX - posX, dz = other.posZ - posZ, far = Math.sqrt(Math.max(Math.abs(dx), Math.abs(dz)));
        if (far < 0.1) return;
        double k = 0.05 * Math.min(1, 1 / far) / far, its = weight(other), mine = 2 * its / (its + weight(this));
        if (!isBeingRidden() && canBePushed()) addVelocity(-dx * k * mine, 0, -dz * k * mine);
        if (!other.isBeingRidden() && other.canBePushed()) other.addVelocity(dx * k * (2 - mine), 0, dz * k * (2 - mine));
    }

    @Override
    protected void collideWithEntity(Entity other) {
        applyEntityCollision(other);
    }
}
