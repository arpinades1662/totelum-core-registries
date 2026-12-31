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
    // What the game called otherwise before each version. One way only: the code is written with the names of 1.20.1.
    fun named(until: String, vararg names: Pair<String, String>) {
        if (current.parsed <= "1.12.2" || current.parsed >= until) return
        for ((now, before) in names) replacements.regex(true) { replace(now, before, "(?!)", "") }
    }
    named("1.16.2",
        "net\\.minecraft\\.world\\.item\\.context\\." to "net.minecraft.world.item.",
        "AbstractPiglin\\b" to "Piglin",
        "getNodeCount\\(\\)" to "getSize()",
        "\\bp\\.getNode\\(" to "p.get(")
    named("1.16",
        "\\bBlockBehaviour\\." to "Block.",
        "net\\.minecraft\\.world\\.entity\\.ai\\.attributes\\.Attributes\\b" to "net.minecraft.world.entity.monster.SharedMonsterAttributes",
        "(?<![\\w.])Attributes\\." to "SharedMonsterAttributes.",
        "isPushedByFluid" to "isPushedByWater",
        "\\bp\\.sound\\(SoundType\\." to "noise(p, SoundType.",
        "addPermanentModifier" to "addModifier",
        // The interface did not take its place from anyone.
        "(?<=\\bGuiComponent\\.(?:fill|blit)\\(|\\bfont\\(\\)\\.draw(?:Shadow)?\\(|\\bscreen\\.renderTooltip\\()g, " to "",
        "(?<!\\w)HumanoidArmorLayer\\b" to "AbstractArmorLayer")
    named("1.15",
        "(?<=\\b(?:e|m|other)\\.)getX\\(\\)" to "x",
        "(?<=\\b(?:e|m|other)\\.)getY\\(\\)" to "y",
        "(?<=\\b(?:e|m|other)\\.)getZ\\(\\)" to "z",
        "InteractionResult\\.CONSUME" to "InteractionResult.SUCCESS",
        "isShiftKeyDown" to "isSneaking",
        "keyShift" to "keySneak",
        "getWindow\\(\\)" to "window",
        "\\bClientLevel\\b" to "MultiPlayerLevel",
        "GlStateManager::_bindTexture" to "GlStateManager::bindTexture",
        "com\\.mojang\\.blaze3d\\.systems\\.RenderSystem" to "com.mojang.blaze3d.platform.GlStateManager",
        "\\bRenderSystem\\.defaultBlendFunc\\(\\)" to "GlStateManager.blendFuncSeparate(770, 771, 1, 0)",
        "\\bRenderSystem\\.(?!defaultBlendFunc)" to "GlStateManager.")
    // By their names.
    named("1.14.3",
        "\\bGameRules\\.RULE_DOMOBLOOT\\b" to "\"doMobLoot\"",
        "\\bGameRules\\.RULE_DOMOBSPAWNING\\b" to "\"doMobSpawning\"",
        "\\bGameRules\\.RULE_MOBGRIEFING\\b" to "\"mobGriefing\"")
    // Forge kept its events somewhere else.
    named("1.14.4",
        "net\\.minecraftforge\\.event\\.TickEvent\\b" to "net.minecraftforge.fml.common.gameevent.TickEvent",
        "net\\.minecraftforge\\.event\\.entity\\.player\\.PlayerEvent\\b" to "net.minecraftforge.fml.common.gameevent.PlayerEvent",
        "\\(Player\\) e\\.getEntity\\(\\)" to "e.getPlayer()",
        "null, MobSpawnType\\.EVENT\\)\\) return;" to "null)) return;",
        "\\bcz, null, MobSpawnType\\.NATURAL\\)" to "cz, null)")
    // It had a private field with the same name. And the one of 1.16.1 shares the table of names with these.
    if (current.project.endsWith("-forge")) named(if (current.project == "1.16.1-forge") "1.16.2" else "1.14.4", "\\bentityData\\." to "dataManager.")
    // 1.13.2 is another game: what does not even have a name here is in Before14 and ClientGrafts.
    named("1.14",
        "import net\\.minecraft\\.(?:world\\.entity\\.(?:MobSpawnType|EntityDimensions|Pose)|world\\.food\\.FoodProperties|world\\.item\\.(?:CrossbowItem|ProjectileWeaponItem)|world\\.phys\\.BlockHitResult|world\\.level\\.ClipContext|tags\\.EntityTypeTags|client\\.ParticleStatus|SharedConstants);" to "",
        "com\\.mojang\\.blaze3d\\.(?:systems\\.RenderSystem|platform\\.GlStateManager)\\b" to "net.minecraft.client.renderer.GlStateManager",
        "com\\.mojang\\.blaze3d\\.platform\\.GLX\\b" to "net.minecraft.client.renderer.OpenGlHelper",
        "\\bGLX\\." to "OpenGlHelper.",
        "\\b(?:RenderSystem|GlStateManager)\\.clearCurrentColor\\(" to "GlStateManager.resetColor(",
        "\\b(?:RenderSystem|GlStateManager)\\.enableTexture\\(" to "GlStateManager.enableTexture2D(",
        "\\b(?:RenderSystem|GlStateManager)\\.disableTexture\\(" to "GlStateManager.disableTexture2D(",
        "\\b(?:RenderSystem|GlStateManager)\\.texEnv\\(" to "GlStateManager.texEnvi(",
        "\\b(?:RenderSystem|GlStateManager)\\.setupSolidRenderingTextureCombine\\(" to "GlStateManager.enableOutlineMode(",
        "\\b(?:RenderSystem|GlStateManager)\\.tearDownSolidRenderingTextureCombine\\(" to "GlStateManager.disableOutlineMode(",
        "getBlockState\\(at\\)\\.isRedstoneConductor\\(level, at\\)" to "getBlockState(at).isNormalCube()",
        "\\bp\\.durability\\(" to "p.defaultDurability(",
        "\\be\\.getDeltaMovement\\(\\)" to "Before14.motion(e)",
        "\\be\\.setDeltaMovement\\(" to "Before14.motion(e, ",
        "\\be\\.getBbWidth\\(\\)" to "e.width",
        "\\be\\.getBbHeight\\(\\)" to "e.height",
        "\\.addFreshEntity\\(" to ".addEntity(",
        "\\(Player p : level\\.players\\(\\)\\)" to "(Player p : level.playerEntities)",
        "\\(ServerPlayer p : level\\.players\\(\\)\\)" to "(net.minecraft.world.entity.player.Player p : level.playerEntities)",
        "getLevelStorage\\(\\)\\.getFolder\\(\\)" to "getSaveHandler().getFolder()",
        "level\\.noCollision\\(new AABB" to "level.noCollision(null, new AABB",
        "\\bMth\\.lerp\\(" to "totelumarpinades.registries.impl.Before14.lerp(",
        "\\bMth\\.rotLerp\\(" to "totelumarpinades.registries.impl.Before14.rotLerp(",
        "\\bHumanoidModel<\\?>" to "HumanoidModel",
        "\\bEntityModel<\\?>" to "EntityModel",
        "\\bMobRenderer<ModCreature, EntityModel<ModCreature>>" to "MobRenderer<ModCreature>",
        "\\bEntityModel<ModCreature>\\(" to "EntityModel(",
        "\\bbody\\.young\\b" to "body.isChild",
        "\\bwho\\.isVisuallySneaking\\(\\)" to "who.isSneaking()",
        "\\bmc\\.screen\\.renderTooltip\\((?:g, )?" to "mc.screen.drawHoveringText(",
        "\\bGuiComponent\\.fill\\((?:g, )?" to "GuiComponent.drawRect(",
        "\\bGuiComponent\\.blit\\((?:g, )?x, y, width, height, u, v, regionWidth, regionHeight, " to "GuiComponent.drawScaledCustomSizeModalRect(x, y, u, v, regionWidth, regionHeight, width, height, ",
        "level\\.getChunkSource\\(\\)\\.hasChunk\\(cx, cz\\) \\? level\\.getChunkSource\\(\\)\\.getChunk\\(cx, cz, false\\) : null" to "level.getChunkSource().getChunk(cx, cz, false, false)",
        "Minecraft\\.getInstance\\(\\)\\.execute\\(" to "Minecraft.getInstance().addScheduledTask(",
        "super\\(Texts\\.translated\\(ui\\.titleKey\\(\\)\\)\\)" to "super()",
        "protected void init\\(\\)" to "protected void initGui()",
        "public void removed\\(\\)" to "public void onGuiClosed()",
        "\\bisPauseScreen\\(\\)" to "doesGuiPauseGame()",
        "\\bmouseScrolled\\(double x, double y, double amount\\)" to "mouseScrolled(double amount)",
        "\\bui\\.scroll\\(x, y, amount\\)" to "ui.scroll(ClientGrafts.mouseX(), ClientGrafts.mouseY(), amount)",
        "\\baddAdditionalSaveData\\(" to "writeAdditional(",
        "\\bremoveWhenFarAway\\(double distance\\)" to "canDespawn()",
        "\\btravel\\(Vec3 input\\)" to "travel(float strafe, float up, float ahead)",
        "hurtAndBreak\\(uses, player, p -> p\\.broadcastBreakEvent\\(EquipmentSlot\\.MAINHAND\\)\\)" to "damageItem(uses, player)",
        "\\bm\\.getOperation\\(\\)\\.ordinal\\(\\)" to "m.getOperation()",
        "AttributeModifier\\.Operation\\.values\\(\\)\\[times \\? 2 : 0\\]" to "times ? 2 : 0",
        // There are no tags of creatures yet.
        "EntityTypeTags\\.getAllTags\\(\\)\\.getTagOrEmpty\\(Ids\\.of\\(tag\\)\\)\\.contains\\(e\\.getType\\(\\)\\)" to "false",
        "else if \\(item instanceof (?:CrossbowItem|ProjectileWeaponItem)\\) kind = Gear\\.Kind\\.[A-Z]+;" to "",
        "if \\(held\\.getItem\\(\\) instanceof CrossbowItem\\) return EntityRef\\.Arms\\.CROSSBOW;" to "",
        "level\\.getEntity\\(e\\.getUUID\\(\\)\\)" to "level.getEntityFromUuid(e.getUUID())",
        "level\\.getMobCategoryCounts\\(\\)\\.getInt\\(MobCategory\\.MONSTER\\)" to "level.countEntities(MobCategory.MONSTER, Integer.MAX_VALUE, true)",
        "\\bm\\.finalizeSpawn\\(level, here, MobSpawnType\\.EVENT, null, null\\)" to "m.onInitialSpawn(here, null, null)",
        "\\(\\(EnderDragon\\) e\\)\\.hurt\\(\\(\\(EnderDragon\\) e\\)\\.getSubEntities\\(\\)\\[2\\], source, amount\\)" to "((EnderDragon) e).attackEntityFromPart(((EnderDragon) e).subEntities[2], source, amount)",
        "\\bplaySound\\(null, e, sound, " to "playSound(null, e.x, e.y, e.z, sound, ",
        "\\buse\\(BlockState state, " to "onBlockActivated(BlockState state, ",
        "InteractionHand hand, BlockHitResult hit\\)" to "InteractionHand hand, net.minecraft.core.Direction side, float hitX, float hitY, float hitZ)",
        "c\\.getHand\\(\\) != InteractionHand\\.MAIN_HAND \\|\\| c\\.getPlayer\\(\\) == null" to "c.getPlayer() == null || c.getItemInHand() != c.getPlayer().getMainHandItem()",
        "SharedConstants\\.getCurrentVersion\\(\\)\\.getName\\(\\)" to "\"1.13.2\"",
        // Here it does not answer with a default value.
        "if \\(!all\\.getOptional\\(key\\)\\.isPresent\\(\\)\\) return null;" to "",
        "Registry\\.register\\(Ids\\.registry\\(p\\.entry\\.registry\\(\\)\\), Ids\\.of\\(p\\.entry\\.id\\(\\)\\), object\\);" to "Ids.registry(p.entry.registry()).put(Ids.of(p.entry.id()), object);",
        "Minecraft\\.getInstance\\(\\)\\.gameRenderer\\.getMainCamera\\(\\)" to "null",
        "camera\\(\\)\\.getPosition\\(\\)" to "ClientGrafts.eye()",
        "camera\\(\\)\\.getYRot\\(\\)" to "ClientGrafts.yaw()",
        "camera\\(\\)\\.getXRot\\(\\)" to "ClientGrafts.pitch()",
        "level\\.getLightColor\\(at, 0\\)" to "level.getCombinedLight(at, 0)",
        "\\bh\\.getType\\(\\) != HitResult" to "h.type != HitResult",
        "\\(\\(BlockHitResult\\) h\\)" to "h",
        "ParticleStatus s = mc\\.options\\.particles;" to "int s = mc.options.particles;",
        "s == ParticleStatus\\.ALL \\|\\| s == ParticleStatus\\.DECREASED" to "s == 0 || s == 1",
        "Sheets\\.bind\\(image\\);\\s+Corners\\.draw\\(true, !lit\\);" to "Sheets.bind(image); ClientGrafts.puffs(!lit);",
        "Items\\.STONE\\b" to "net.minecraft.world.level.block.Blocks.STONE")
    // Those that changed their parameters in 1.14.3 and 1.14.4 keep the name of Fabric.
    if (current.project.endsWith("-fabric")) {
        named("1.14.3", "getGameRules\\(\\)\\.getBoolean" to "getGameRules().method_8355")
        named("1.14.4", "getNavigation\\(\\)\\.createPath" to "getNavigation().method_6348")
    }
}

// Up to 1.18.2, Forge does not show LWJGL to the compiler, though the game has it.
if (stonecutter.current.project.endsWith("-forge") && stonecutter.current.parsed > "1.12.2" && stonecutter.current.parsed < "1.19") dependencies {
    for (part in listOf("lwjgl", "lwjgl-opengl", "lwjgl-stb")) "compileOnly"("org.lwjgl:$part:3.2.2")
}

// The mixins of this node; each class has the same condition in its first line.
val commonMixins = listOf("LivingEntityMixin", "ServerPlayerMixin", "BlockItemMixin") + (if (stonecutter.current.project.endsWith("-fabric")) listOf("PlayerListMixin") else listOf()) +
    (if (stonecutter.current.project.endsWith("-fabric") && stonecutter.current.parsed >= "1.16" && stonecutter.current.parsed < "1.16.2") listOf("BreakMixin") else listOf()) +
    (if (stonecutter.current.project.endsWith("-fabric") && stonecutter.current.parsed < "1.14.4") listOf("BreakMixin", "JoinMixin", "BlockLooksMixin") else listOf()) +
    (if (stonecutter.current.project in setOf("1.15-fabric", "1.15.1-fabric")) listOf("BreakMixin", "JoinMixin") else listOf()) +
    (if (stonecutter.current.project == "1.16-fabric") listOf("JoinMixin") else listOf())
val clientMixins = listOf("GolemTextureMixin", "ReloadMixin", "ClicksMixin", "ZoomMixin", "CrosshairMixin", "HandMixin", "InputMixin", "SprintMixin", "MouseMixin", "InventoryMixin") +
    (if (stonecutter.current.parsed < "1.21.9") listOf() else listOf("BobMixin", "PuffMixin")) +
    (if (stonecutter.current.parsed < "1.21.6") listOf() else if (stonecutter.current.parsed < "26.2") listOf("GlBufferMixin") else listOf("FeaturesMixin")) +
    listOf("ArmPoseMixin", "ArmsMixin", "WearMixin", "WearArmMixin") +
    (if (stonecutter.current.parsed < "1.21.2") listOf() else listOf("ArmsStateMixin")) +
    (if (stonecutter.current.parsed < "1.21.4") listOf("ItemMeshMixin") else listOf("SpecialModelsMixin", "ItemViewMixin")) +
    (if (stonecutter.current.parsed < "1.16") listOf("ItemPlaceMixin") else listOf()) +
    (if (stonecutter.current.parsed < "1.15" && stonecutter.current.project.endsWith("-fabric")) listOf("LateMixin", "HudMixin") else listOf()) +
    (if (stonecutter.current.project == "1.15-fabric") listOf("HudMixin") else listOf()) +
    (if (stonecutter.current.project in setOf("1.21-forge", "1.21.6-forge", "1.21.7-forge")) listOf("HudMixin") else listOf())
tasks.named<ProcessResources>("processResources") {
    val common = commonMixins.joinToString { "\"$it\"" }
    val client = clientMixins.joinToString { "\"$it\"" }
    inputs.property("mixins", "$common / $client")
    filesMatching("*.mixins.json") { filter { l: String -> l.replace("@comunes@", common).replace("@cliente@", client) } }
}
