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

// The mixins of this node; each class has the same condition in its first line.
val clientMixins = listOf("GolemTextureMixin", "ReloadMixin", "ClicksMixin", "ZoomMixin", "CrosshairMixin", "HandMixin", "InputMixin", "SprintMixin") +
    (if (stonecutter.current.parsed < "1.21.9") listOf() else listOf("BobMixin")) +
    listOf("ArmPoseMixin", "ArmsMixin") +
    (if (stonecutter.current.parsed < "1.21.2") listOf() else listOf("ArmsStateMixin")) +
    (if (stonecutter.current.parsed < "1.21.4") listOf("ItemMeshMixin") else listOf("SpecialModelsMixin", "ItemViewMixin"))
tasks.named<ProcessResources>("processResources") {
    val list = clientMixins.joinToString { "\"$it\"" }
    inputs.property("clientMixins", list)
    filesMatching("*.mixins.json") { filter { l: String -> l.replace("@cliente@", list) } }
}
