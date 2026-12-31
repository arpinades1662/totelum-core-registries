package totelumarpinades.registries.impl.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

/** A sound that goes with the entity that makes it. */
public final class Following extends MovingSound {
    private final Entity who;

    private Following(SoundEvent sound, Entity who, float volume, float pitch) {
        super(/*? if >=1.9 {*/sound, SoundCategory.NEUTRAL/*?} else {*//*sound.getSoundName()*//*?}*/);
        this.who = who;
        this.volume = volume;
        this.pitch = pitch;
        update();
    }

    /** The place is for those that this client does not know. */
    public static void play(int id, SoundEvent sound, float x, float y, float z, float volume, float pitch) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null) return;
        Entity who = mc.world.getEntityByID(id);
        mc.getSoundHandler().playSound(who == null ? new PositionedSoundRecord(/*? if >=1.9 {*/sound, SoundCategory.NEUTRAL/*?} else {*//*sound.getSoundName()*//*?}*/, volume, pitch, x, y, z) : new Following(sound, who, volume, pitch));
    }

    @Override
    public void update() {
        donePlaying = who.isDead;
        xPosF = (float) who.posX;
        yPosF = (float) who.posY;
        zPosF = (float) who.posZ;
    }
}
