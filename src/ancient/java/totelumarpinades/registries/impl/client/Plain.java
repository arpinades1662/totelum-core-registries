//? if <1.9 {
package totelumarpinades.registries.impl.client;

import net.minecraft.client.audio.PositionedSound;
import net.minecraft.util.ResourceLocation;

/** A sound that comes from nowhere. */
final class Plain extends PositionedSound {
    Plain(ResourceLocation sound, float volume, float pitch) {
        super(sound);
        this.volume = volume;
        this.pitch = pitch;
        attenuationType = AttenuationType.NONE;
    }
}
//?}
