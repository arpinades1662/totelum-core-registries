//? if >=1.8 <1.9 {
package totelumarpinades.registries.old;

import net.minecraft.util.EnumParticleTypes;

public final class OnEnumParticleTypes {
    private OnEnumParticleTypes() {
    }

    public static EnumParticleTypes getByName(String name) {
        for (EnumParticleTypes p : EnumParticleTypes.values()) if (p.getParticleName().equals(name)) return p;
        return null;
    }
}
//?}
