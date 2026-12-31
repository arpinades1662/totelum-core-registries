package totelumarpinades.registries.impl;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
//? if >=1.16 {
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
//?}
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import totelumarpinades.registries.api.ByteReader;
import totelumarpinades.registries.api.ByteWriter;
import totelumarpinades.registries.api.CreatureMind;
import totelumarpinades.registries.api.CreatureRef;
import totelumarpinades.registries.api.CreatureSpec;
import totelumarpinades.registries.api.Totelum;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

//? if fabric && >=1.16 {
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
//?}
//? if >=1.21.2 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
*///?}
//? if >=1.21.6 {
/*import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.nio.ByteBuffer;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

/** The body of every creature made with {@link CreatureSpec}. The game moves nothing by itself: only the mind gives orders. */
public final class ModCreature extends Mob {
    private static final Map<EntityType<?>, CreatureSpec> SPECS = new ConcurrentHashMap<>();
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(ModCreature.class, EntityDataSerializers.FLOAT);
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Integer>[] SLOTS = new EntityDataAccessor[CreatureRef.SLOTS];

    static {
        for (int i = 0; i < SLOTS.length; i++) SLOTS[i] = SynchedEntityData.defineId(ModCreature.class, EntityDataSerializers.INT);
    }

    /** On a client, what to do with each one around, seen or not: when it arrives and every couple of seconds. */
    public static Consumer<ModCreature> seen = e -> {
    };
    /** What the client remembers about it, for its drawer. */
    public final Object[] memory = new Object[1];
    final CreatureBody body = new CreatureBody(this);
    private CreatureMind mind;
    private byte[] saved;

    float heading;
    double speed;
    double climb;
    boolean ordered;
    double jump;
    boolean stopped;
    // Speed that others gave it, in blocks per tick. It fades apart from its own.
    private Vec3 pushed = Vec3.ZERO;
    private Vec3 own = Vec3.ZERO;

    ModCreature(EntityType<? extends ModCreature> type, Level level) {
        super(type, level);
        //? if >=26.4 {
        /*lookControl = new LookControl() {
            @Override
            public void setLookAt(double x, double y, double z) {
            }

            @Override
            public void setLookAt(double x, double y, double z, float turn, float tilt) {
            }

            @Override
            public void tick() {
            }

            @Override
            public boolean isLookingAtTarget() {
                return false;
            }

            @Override
            public Vec3 getWantedPosition() {
                return getEyePosition();
            }
        };
        *///?} else {
        lookControl = new LookControl(this) {
            @Override
            public void tick() {
            }
        };
        //?}
        setPersistenceRequired();
        //? if >=1.19.4 && <1.20.5 {
        setMaxUpStep(SPECS.get(type).step());
        //?} elif <1.19.4 {
        /*maxUpStep = SPECS.get(type).step();
        *///?}
        //? if <1.14 {
        /*refreshDimensions();
        *///?}
    }

    static EntityType<ModCreature> create(CreatureSpec s) {
        MobCategory kind = s.medium() == CreatureSpec.Medium.WATER ? MobCategory.WATER_CREATURE : MobCategory.CREATURE;
        //? if >=1.16 || (forge && >=1.14) {
        EntityType.Builder<ModCreature> b = EntityType.Builder.<ModCreature>of(ModCreature::new, kind).sized(s.width(), s.height());
        //?}
        //? if >=1.16 {
        b.clientTrackingRange((s.tracking() + 15) / 16).updateInterval(2);
        //?} elif forge && >=1.14 {
        /*b.setTrackingRange((s.tracking() + 15) / 16).setUpdateInterval(2);
        *///?}
        //? if >=1.20.5 {
        /*b.eyeHeight(s.eyeHeight());
        *///?}
        //? if >=1.21.2 {
        /*EntityType<ModCreature> type = b.build(ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(s.id())));
        *///?} elif forge && <1.14 {
        /*// It has to say what it is going to be made of, and only then does it have a name.
        EntityType<?>[] mine = new EntityType<?>[1];
        @SuppressWarnings("unchecked")
        EntityType<ModCreature> type = EntityType.Builder.create(ModCreature.class, w -> new ModCreature((EntityType<ModCreature>) mine[0], w)).tracker(s.tracking(), 2, true).build("minecraft:pig");
        mine[0] = type;
        *///?} elif >=1.16 || forge {
        // The name only looks for how the saves of old versions were, and complains if there is nothing.
        EntityType<ModCreature> type = b.build("minecraft:pig");
        //?} elif <1.14.4 || (>=1.15 && <1.15.2) {
        /*EntityType<ModCreature> type = net.fabricmc.fabric.api.entity.FabricEntityTypeBuilder.<ModCreature>create(kind, (EntityType.EntityFactory<ModCreature>) ModCreature::new)
                .size(EntityDimensions.scalable(s.width(), s.height())).trackable(s.tracking(), 2).build();
        *///?} else {
        /*EntityType<ModCreature> type = net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder.<ModCreature>create(kind, ModCreature::new)
                .dimensions(EntityDimensions.scalable(s.width(), s.height())).trackable(s.tracking(), 2).build();
        *///?}
        SPECS.put(type, s);
        //? if fabric && >=1.16 {
        FabricDefaultAttributeRegistry.register(type, attributes(s));
        //?}
        return type;
    }

    @SuppressWarnings("unchecked")
    public static void each(BiConsumer<EntityType<ModCreature>, CreatureSpec> out) {
        SPECS.forEach((type, s) -> out.accept((EntityType<ModCreature>) type, s));
    }

    //? if >=1.16 {
    /** Forge and NeoForge ask for the attributes of every creature at once. */
    @SuppressWarnings("unchecked")
    static void attributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> out) {
        SPECS.forEach((type, s) -> out.accept((EntityType<? extends LivingEntity>) type, attributes(s).build()));
    }
    //?}

    public static CreatureSpec spec(EntityType<?> type) {
        return SPECS.get(type);
    }

    //? if >=1.16 {
    static AttributeSupplier.Builder attributes(CreatureSpec s) {
        AttributeSupplier.Builder b = Mob.createMobAttributes().add(Attributes.MAX_HEALTH, s.health()).add(Attributes.ATTACK_DAMAGE, s.damage()).add(Attributes.ARMOR, s.armor())
                .add(Attributes.KNOCKBACK_RESISTANCE, s.steadiness()).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 48);
        //? if >=1.20.5 {
        /*b.add(Attributes.STEP_HEIGHT, s.step());
        *///?}
        return b;
    }
    //?} else {
    /*// Each one asks for its own as it is born.
    @Override
    protected void registerAttributes() {
        super.registerAttributes();
        CreatureSpec s = SPECS.get(getType());
        getAttributes().registerAttribute(Attributes.ATTACK_DAMAGE);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(s.health());
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(s.damage());
        getAttribute(Attributes.ARMOR).setBaseValue(s.armor());
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(s.steadiness());
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25);
        getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(48);
    }
    *///?}

    public CreatureSpec spec() {
        return SPECS.get(getType());
    }

    // ------------------------------------- what the game calls otherwise

    //? if <1.20 {
    /*private Level level() {
        return level;
    }

    private boolean onGround() {
        return onGround;
    }
    *///?}

    //? if <1.17 {
    /*private float getYRot() {
        return yRot;
    }

    private boolean isRemoved() {
        return removed;
    }
    *///?}

    //? if <1.16 {
    /*public boolean isDeadOrDying() {
        return getHealth() <= 0;
    }

    private void setOnGround(boolean on) {
        onGround = on;
    }
    *///?}
    //? if <1.14 {
    /*private void refreshDimensions() {
        CreatureSpec s = spec();
        setSize(s.width() * size(), s.height() * (isDeadOrDying() ? size() * 0.45f : size()));
    }

    @Override
    public float getEyeHeight() {
        CreatureSpec s = spec();
        return s == null ? height * 0.85f : s.eyeHeight() * height / s.height();
    }

    private float getBbWidth() {
        return width;
    }

    private float getBbHeight() {
        return height;
    }

    private Vec3 getDeltaMovement() {
        return Before14.motion(this);
    }

    private void setDeltaMovement(Vec3 v) {
        Before14.motion(this, v);
    }

    private void move(MoverType how, Vec3 v) {
        move(how, v.x, v.y, v.z);
    }
    *///?}
    //? if <1.15 {
    /*private double getX() {
        return x;
    }

    private double getY() {
        return y;
    }

    private double getZ() {
        return z;
    }
    *///?}

    private void vanish() {
        //? if >=1.17 {
        remove(RemovalReason.KILLED);
        //?} else {
        /*remove();
        *///?}
    }

    /** Its legs move as much as it has moved. */
    private void walk() {
        //? if >=1.19.4 {
        calculateEntityAnimation(false);
        //?} elif >=1.16 {
        /*calculateEntityAnimation(this, false);
        *///?} else {
        /*double dx = getX() - xo, dz = getZ() - zo;
        animationSpeedOld = animationSpeed;
        animationSpeed += (Math.min(1, (float) Math.sqrt(dx * dx + dz * dz) * 4) - animationSpeed) * 0.4f;
        animationPosition += animationSpeed;
        *///?}
    }

    // ------------------------------------------------------------- data

    //? if >=1.20.5 {
    /*@Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SIZE, 1f);
        for (EntityDataAccessor<Integer> s : SLOTS) b.define(s, 0);
    }
    *///?} else {
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SIZE, 1f);
        for (EntityDataAccessor<Integer> s : SLOTS) entityData.define(s, 0);
    }
    //?}

    public int slot(int n) {
        return entityData.get(SLOTS[n]);
    }

    void slot(int n, int value) {
        entityData.set(SLOTS[n], value);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    void resize(float size) {
        if (!(size > 0) || Float.isInfinite(size)) return;
        entityData.set(SIZE, size);
        refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) refreshDimensions();
    }

    //? if >=1.14 {
    /** Lying dead it is lower. */
    private EntityDimensions measures() {
        return getType().getDimensions().scale(size(), isDeadOrDying() ? size() * 0.45f : size());
    }

    //? if >=1.20.5 {
    /*@Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return measures();
    }
    *///?} else {
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return measures();
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions d) {
        CreatureSpec s = SPECS.get(getType());
        return s == null ? d.height * 0.85f : s.eyeHeight() * d.height / s.height();
    }
    //?}
    //?}

    //? if >=1.21.6 {
    /*@Override
    public void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("TotelumSize", size());
        for (int i = 0; i < SLOTS.length; i++) tag.putInt("TotelumSlot" + i, slot(i));
        tag.store("TotelumMind", Codec.BYTE_BUFFER, ByteBuffer.wrap(thoughts()));
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        float size = tag.getFloatOr("TotelumSize", -1);
        if (size < 0) return;
        for (int i = 0; i < SLOTS.length; i++) slot(i, tag.getIntOr("TotelumSlot" + i, 0));
        saved = tag.read("TotelumMind", Codec.BYTE_BUFFER).map(b -> {
            byte[] all = new byte[b.remaining()];
            b.duplicate().get(all);
            return all;
        }).orElse(null);
        resize(size);
    }
    *///?} else {
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("TotelumSize", size());
        for (int i = 0; i < SLOTS.length; i++) tag.putInt("TotelumSlot" + i, slot(i));
        tag.putByteArray("TotelumMind", thoughts());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (!tag.contains("TotelumSize")) return;
        //? if >=1.21.5 {
        /*for (int i = 0; i < SLOTS.length; i++) slot(i, tag.getIntOr("TotelumSlot" + i, 0));
        saved = tag.getByteArray("TotelumMind").orElse(null);
        resize(tag.getFloatOr("TotelumSize", 1));
        *///?} else {
        for (int i = 0; i < SLOTS.length; i++) slot(i, tag.getInt("TotelumSlot" + i));
        saved = tag.getByteArray("TotelumMind");
        resize(tag.getFloat("TotelumSize"));
        //?}
    }
    //?}

    /** What its mind wants to keep. */
    private byte[] thoughts() {
        // It may be saved before its first tick: without this, what was decided for it would be lost.
        if (mind == null && saved == null && !level().isClientSide()) mind();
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
        if (mind == null && !level().isClientSide()) {
            boolean corpse = isDeadOrDying();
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
    protected void registerGoals() {
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
            }
        };
    }

    //? if >=1.21.2 {
    /*@Override
    protected void customServerAiStep(ServerLevel level) {
        think();
    }
    *///?} else {
    @Override
    protected void customServerAiStep() {
        think();
    }
    //?}

    private void think() {
        ordered = false;
        speed = 0;
        climb = 0;
        mind().tick();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && tickCount % 40 == 1) seen.accept(this);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // The body looks where it is turned, without the turns that the game makes up from its movement.
        yBodyRot = getYRot();
    }

    //? if >=1.21.5 {
    /*@Override
    protected void tickHeadTurn(float yaw) {
        yBodyRot = getYRot();
    }
    *///?} else {
    @Override
    protected float tickHeadTurn(float yaw, float distance) {
        yBodyRot = getYRot();
        return distance;
    }
    //?}

    // --------------------------------------------------------- movement

    @Override
    public void travel(Vec3 input) {
        if (level().isClientSide()) {
            // The server moves it; here it only follows.
            walk();
            return;
        }
        // With NoAI nobody gives it orders, and the last one does not count.
        if (isNoAi()) {
            speed = climb = jump = 0;
            pushed = own = Vec3.ZERO;
            setDeltaMovement(Vec3.ZERO);
            walk();
            return;
        }
        // Dead, it lets go of whatever it held on to.
        if (noPhysics && isDeadOrDying()) noPhysics = false;
        if (noPhysics) {
            holds();
            return;
        }
        CreatureSpec s = spec();
        Vec3 now = getDeltaMovement(), extra = now.subtract(own);
        // What others added since the last tick: blows, currents, explosions.
        pushed = pushed.add(extra.x, 0, extra.z);
        boolean wet = isInWater() || isInLava(), swims = s.medium() != CreatureSpec.Medium.LAND && (wet || climb != 0);
        double keep = onGround() ? 0.55 : wet ? 0.8 : 0.95, v = speed / 20, r = Math.toRadians(heading), y = now.y;
        if (wet) v = Math.min(v, s.medium() == CreatureSpec.Medium.LAND ? 0.085 : v);
        if (swims) {
            // The dead sink slowly.
            y = isDeadOrDying() ? Math.max(y - 0.004, -0.04) : climb / 20;
        } else if (wet) {
            // Land animals float with the back out of the water.
            double deep = /*? if >=1.16 {*/getFluidHeight(net.minecraft.tags.FluidTags.WATER)/*?} else {*//*getWaterHeight()*//*?}*/ / Math.max(0.1, getBbHeight());
            y = y * 0.75 + (deep > 0.62 ? 0.045 : deep > 0.5 ? 0.008 : -0.012);
        } else {
            y = (y - 0.08) * 0.98;
        }
        if (jump > 0) {
            if (onGround() || wet) y = Math.sqrt(2 * 0.08 * jump) * 1.06;
            jump = 0;
        }
        pushed = new Vec3(pushed.x * keep, 0, pushed.z * keep);
        if (pushed.lengthSqr() < 1e-5) pushed = Vec3.ZERO;
        Vec3 want = new Vec3(-Math.sin(r) * v + pushed.x, y, Math.cos(r) * v + pushed.z);
        setDeltaMovement(want);
        // Afloat against the bank it climbs out, as if it were standing.
        if (wet && s.medium() != CreatureSpec.Medium.WATER && horizontalCollision) setOnGround(true);
        //? if <1.19.4 {
        /*maxUpStep = step(s.step());
        *///?}
        double x0 = getX(), z0 = getZ();
        move(MoverType.SELF, want);
        double dx = getX() - x0, dz = getZ() - z0, asked = Math.sqrt(want.x * want.x + want.z * want.z);
        stopped = asked > 0.02 && Math.sqrt(dx * dx + dz * dz) < asked * 0.4;
        // While this is on, the clients see the ground fly up under its feet.
        boolean runs = onGround() && dx * dx + dz * dz > 0.06;
        if (runs != isSprinting()) setSharedFlag(3, runs);
        Vec3 after = getDeltaMovement();
        own = new Vec3(want.x, after.y, want.z);
        setDeltaMovement(own);
        if (isInWater() || s.medium() == CreatureSpec.Medium.AIR || s.medium() == CreatureSpec.Medium.WATER) fallDistance = 0;
        walk();
    }

    /** A ghost: it goes just where it is told, and what others push it does not count. */
    private void holds() {
        double v = speed / 20, r = Math.toRadians(heading);
        own = new Vec3(-Math.sin(r) * v, climb / 20, Math.cos(r) * v);
        pushed = Vec3.ZERO;
        jump = 0;
        stopped = false;
        fallDistance = 0;
        setDeltaMovement(own);
        setPos(getX() + own.x, getY() + own.y, getZ() + own.z);
        // It has something to hold on to: it is not falling.
        setOnGround(true);
        if (isSprinting()) setSharedFlag(3, false);
        walk();
    }

    /** Banks are as high as a block: out of the water it climbs them, however short its legs are. */
    private float step(float usual) {
        return isInWater() && spec().medium() == CreatureSpec.Medium.AMPHIBIOUS ? Math.max(1.05f, usual) : usual;
    }

    //? if >=1.19.4 {
    @Override
    public float maxUpStep() {
        return step(super.maxUpStep());
    }
    //?}

    /** How long it holds its breath is up to its mind. */
    @Override
    protected int decreaseAirSupply(int air) {
        CreatureSpec.Medium m = spec().medium();
        return m == CreatureSpec.Medium.WATER || m == CreatureSpec.Medium.AMPHIBIOUS ? air : super.decreaseAirSupply(air);
    }

    /** Those who live in the water are not carried away by it. */
    @Override
    public boolean isPushedByFluid() {
        return spec().medium() != CreatureSpec.Medium.WATER && super.isPushedByFluid();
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
        setPos(x, y, z);
        pushed = own = Vec3.ZERO;
        setDeltaMovement(Vec3.ZERO);
    }

    void shove(double x, double y, double z) {
        if (!EntityImpl.real(x, y, z)) return;
        setDeltaMovement(getDeltaMovement().add(x / 20, y / 20, z / 20));
        //? if >=1.21.11 {
        /*needsSync = true;
        *///?} else {
        hasImpulse = true;
        //?}
    }

    double[] path(double x, double y, double z, float range) {
        if (!new WorldImpl(level()).isLoaded(x, z)) return null;
        getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(range);
        Path p = getNavigation().createPath(new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z))/*? if >=1.14.4 {*/, 1/*?}*/);
        if (p == null || p.getNodeCount() == 0) return null;
        double[] way = new double[p.getNodeCount() * 3];
        double half = Math.floor(getBbWidth() + 1) / 2;
        for (int i = 0; i < p.getNodeCount(); i++) {
            way[i * 3] = p.getNode(i).x + half;
            way[i * 3 + 1] = p.getNode(i).y;
            way[i * 3 + 2] = p.getNode(i).z + half;
        }
        return way;
    }

    // ----------------------------------------------------- blows and end

    //? if >=1.21.2 {
    /*@Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        float left = isInvulnerableTo(level, source) ? amount : felt(source, amount);
        return (left > 0 || amount <= 0) && super.hurtServer(level, source, left);
    }
    *///?} else {
    @Override
    public boolean hurt(DamageSource source, float amount) {
        float left = level().isClientSide() || isInvulnerableTo(source) ? amount : felt(source, amount);
        return (left > 0 || amount <= 0) && super.hurt(source, left);
    }
    //?}

    /** What its mind leaves of a blow. */
    private float felt(DamageSource source, float amount) {
        //? if >=26.3 {
        /*int still = damageCooldownTime;
        *///?} else {
        int still = invulnerableTime;
        //?}
        // Nobody escapes from /kill and from falling out of the world. Right after a blow, the game ignores the weaker ones.
        if (!isAlive() || EntityHooks.absolute(source) || still > 10 && amount <= lastHurt) return amount;
        return mind().hurt(EntityHooks.hit(source), amount);
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !dead;
        super.die(source);
        if (!first || !dead || level().isClientSide()) return;
        // It falls with the speed it had, and soon stops.
        pushed = new Vec3(own.x, 0, own.z);
        speed = climb = jump = 0;
        mind().died(EntityImpl.orNull(source.getEntity()));
        // With /kill, or out of the world, the body does not stay. The game saves how long it has been dead.
        if (EntityHooks.absolute(source)) deathTime = Math.max(0, mind().lies() - 20);
    }

    /** The command also clears a body, if it is given its UUID: selectors do not see the dead. */
    //? if >=1.21.2 {
    /*@Override
    public void kill(ServerLevel level) {
        if (isDeadOrDying()) vanish();
        else super.kill(level);
    }
    *///?} else {
    @Override
    public void kill() {
        if (isDeadOrDying()) vanish();
        else super.kill();
    }
    //?}

    @Override
    protected void tickDeath() {
        if (blocksBuilding) {
            blocksBuilding = false;
            refreshDimensions();
        }
        ++deathTime;
        if (!level().isClientSide() && deathTime >= mind().lies() && !isRemoved()) vanish();
    }

    //? if <1.16 {
    /*@Override
    protected boolean mobInteract(Player player, InteractionHand hand) {
        return touched(player, hand) != InteractionResult.PASS;
    }
    *///?} else {
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return touched(player, hand);
    }
    //?}

    private InteractionResult touched(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        PlayerImpl p = new PlayerImpl(player);
        if (level().isClientSide()) return spec().takes().test(p.mainHand().id()) ? InteractionResult.CONSUME : InteractionResult.PASS;
        return mind().use(p) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    /** With the dead, the game only asks here. */
    //? if >=26.1 {
    /*@Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 where) {
        return lying(player, hand) ? body(player) : super.interact(player, hand, where);
    }
    *///?} else {
    @Override
    public InteractionResult interactAt(Player player, Vec3 where, InteractionHand hand) {
        return lying(player, hand) ? body(player) : super.interactAt(player, where, hand);
    }
    //?}

    private boolean lying(Player player, InteractionHand hand) {
        return isDeadOrDying() && hand == InteractionHand.MAIN_HAND && !level().isClientSide() && !player.isSpectator();
    }

    private InteractionResult body(Player player) {
        return mind().useBody(new PlayerImpl(player)) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    // ------------------------------------------------- what it never does

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    //? if >=1.15 && <1.21.9 {
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }
    //?}

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    //? if >=1.21 {
    /*@Override
    public boolean canBeLeashed() {
        return false;
    }
    *///?} else {
    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }
    //?}

    /** The game hides the small ones much nearer than where the players receive them. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double far = spec().tracking() * getViewScale();
        return distance < far * far;
    }

    /** Where some of it can be seen: more than its body takes. */
    public AABB sight() {
        double r = spec().viewRadius() * size(), down = spec().medium() == CreatureSpec.Medium.LAND ? 0.5 : r;
        return new AABB(getX() - r, getY() - down, getZ() - r, getX() + r, getY() + Math.max(r, getBbHeight()), getZ() + r);
    }

    //? if <1.21.2 {
    @Override
    public AABB getBoundingBoxForCulling() {
        return sight();
    }
    //?}

    @Override
    public int getMaxHeadYRot() {
        return 180;
    }

    /** Boats and carts pick up whatever touches them. */
    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    /** Whoever keeps count of them expects to find them in their world. */
    //? if >=1.21 {
    /*@Override
    public boolean canUsePortal(boolean carried) {
        return false;
    }
    *///?} else {
    @Override
    public boolean canChangeDimensions() {
        return false;
    }
    //?}

    //? if >=1.21.6 {
    /*@Override
    public boolean canBeCollidedWith(Entity other) {
        return false;
    }
    *///?} elif >=1.16.2 {
    @Override
    public boolean canBeCollidedWith() {
        return false;
    }
    //?}

    private static double weight(Entity e) {
        if (e instanceof ModCreature) return ((ModCreature) e).spec().weight() * Math.pow(((ModCreature) e).size(), 3);
        return e instanceof Player ? 80 : e.getBbWidth() * e.getBbWidth() * e.getBbHeight() * 270;
    }

    /** Like in the game, but each one moves according to what the other weighs. */
    @Override
    public void push(Entity other) {
        if (isPassengerOfSameVehicle(other) || other.noPhysics || noPhysics) return;
        double dx = other.getX() - getX(), dz = other.getZ() - getZ(), far = Math.sqrt(Math.max(Math.abs(dx), Math.abs(dz)));
        if (far < 0.1) return;
        double k = 0.05 * Math.min(1, 1 / far) / far, its = weight(other), mine = 2 * its / (its + weight(this));
        if (!isVehicle() && isPushable()) push(-dx * k * mine, 0, -dz * k * mine);
        if (!other.isVehicle() && other.isPushable()) other.push(dx * k * (2 - mine), 0, dz * k * (2 - mine));
    }

    @Override
    protected void doPush(Entity other) {
        push(other);
    }
}
