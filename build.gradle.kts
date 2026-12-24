plugins {
    id("totelum.mod")
}

stonecutter {
    // 26.4 convirtió los sonidos de bloque en datos; las constantes se llaman igual en otra clase.
    replacements.string(current.parsed >= "26.4") {
        replace("net.minecraft.world.level.block.SoundType", "net.minecraft.world.level.block.sounds.BlockSoundSets")
    }
    replacements.string(current.parsed >= "26.4") {
        replace("SoundType.", "BlockSoundSets.")
    }
}