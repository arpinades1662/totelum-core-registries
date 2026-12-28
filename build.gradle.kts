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

// Up to 1.18.2, Forge does not show LWJGL to the compiler, though the game has it.
if (stonecutter.current.project.endsWith("-forge") && stonecutter.current.parsed > "1.12.2" && stonecutter.current.parsed < "1.19") dependencies {
    for (part in listOf("lwjgl", "lwjgl-opengl", "lwjgl-stb")) "compileOnly"("org.lwjgl:$part:3.2.2")
}

// The mixins of this node; each class has the same condition in its first line.
val commonMixins = listOf("LivingEntityMixin", "ServerPlayerMixin", "BlockItemMixin") + (if (stonecutter.current.project.endsWith("-fabric")) listOf("PlayerListMixin") else listOf())
val clientMixins = listOf("GolemTextureMixin", "ReloadMixin", "ClicksMixin", "ZoomMixin", "CrosshairMixin", "HandMixin", "InputMixin", "SprintMixin", "MouseMixin", "InventoryMixin") +
    (if (stonecutter.current.parsed < "1.21.9") listOf() else listOf("BobMixin", "PuffMixin")) +
    (if (stonecutter.current.parsed < "1.21.6") listOf() else if (stonecutter.current.parsed < "26.2") listOf("GlBufferMixin") else listOf("FeaturesMixin")) +
    listOf("ArmPoseMixin", "ArmsMixin", "WearMixin", "WearArmMixin") +
    (if (stonecutter.current.parsed < "1.21.2") listOf() else listOf("ArmsStateMixin")) +
    (if (stonecutter.current.parsed < "1.21.4") listOf("ItemMeshMixin") else listOf("SpecialModelsMixin", "ItemViewMixin"))
tasks.named<ProcessResources>("processResources") {
    val common = commonMixins.joinToString { "\"$it\"" }
    val client = clientMixins.joinToString { "\"$it\"" }
    inputs.property("mixins", "$common / $client")
    filesMatching("*.mixins.json") { filter { l: String -> l.replace("@comunes@", common).replace("@cliente@", client) } }
}
