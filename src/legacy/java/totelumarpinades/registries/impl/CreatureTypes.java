package totelumarpinades.registries.impl;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
//? if >=1.12.2 {
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
//?} else {
/*import net.minecraftforge.fml.common.registry.EntityRegistry;
*///?}
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import totelumarpinades.registries.api.CreatureSpec;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * In 1.12.2 the type of an entity is its class: saves, spawns and trackers go from one to the other. So each creature gets
 * a class of its own, an empty child of {@link ModCreature} made while the game loads.
 */
public final class CreatureTypes {
    /** Forge gives these numbers to the network, one series for each mod. High, so as not to step on those that the mod gives by itself. */
    private static final int FIRST = 1000;
    private static final Map<Class<?>, CreatureSpec> SPECS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> NUMBERS = new HashMap<>();
    private static final Nursery NURSERY = new Nursery();

    private static final class Nursery extends ClassLoader {
        Nursery() {
            super(ModCreature.class.getClassLoader());
        }

        Class<?> define(String name, byte[] data) {
            return defineClass(name, data, 0, data.length);
        }
    }

    private CreatureTypes() {
    }

    static synchronized Object create(CreatureSpec s) {
        int number = NUMBERS.merge(s.modId(), FIRST, (had, first) -> had + 1);
        Class<? extends ModCreature> type = child(s, number);
        SPECS.put(type, s);
        int far = (s.tracking() + 15) / 16 * 16;
        //? if >=1.12.2 {
        return EntityEntryBuilder.<ModCreature>create().entity(type).id(new ResourceLocation(s.id()), number).name(s.modId() + "." + s.name())
                .tracker(far, 2, false).build();
        //?} else if >=1.11 {
        /*EntityRegistry.registerModEntity(new ResourceLocation(s.id()), type, s.modId() + "." + s.name(), number, s.modId(), far, 2, false);
        return EntityRegistry.getEntry(type);
        *///?} else {
        /*EntityRegistry.registerModEntity(type, s.name(), number, s.modId(), far, 2, false);
        return type;
        *///?}
    }

    private static Class<? extends ModCreature> child(CreatureSpec s, int number) {
        String mother = Type.getInternalName(ModCreature.class), world = "(" + Type.getDescriptor(World.class) + ")V";
        // The number keeps apart two names that differ in a sign that a class cannot have.
        String name = (mother + "s/" + s.modId() + "/" + s.name()).replaceAll("[^A-Za-z0-9/]", "_") + "_" + number;
        ClassWriter w = new ClassWriter(0);
        w.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, name, null, mother, null);
        MethodVisitor m = w.visitMethod(Opcodes.ACC_PUBLIC, "<init>", world, null, null);
        m.visitCode();
        m.visitVarInsn(Opcodes.ALOAD, 0);
        m.visitVarInsn(Opcodes.ALOAD, 1);
        m.visitMethodInsn(Opcodes.INVOKESPECIAL, mother, "<init>", world, false);
        m.visitInsn(Opcodes.RETURN);
        m.visitMaxs(2, 2);
        m.visitEnd();
        w.visitEnd();
        return NURSERY.define(name.replace('/', '.'), w.toByteArray()).asSubclass(ModCreature.class);
    }

    static CreatureSpec spec(Class<?> type) {
        CreatureSpec s = SPECS.get(type);
        if (s == null) throw new IllegalStateException(type + " is not a registered creature");
        return s;
    }

    @SuppressWarnings("unchecked")
    public static void each(BiConsumer<Class<ModCreature>, CreatureSpec> out) {
        SPECS.forEach((type, s) -> out.accept((Class<ModCreature>) type, s));
    }
}
