package totelumarpinades.registries.impl;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.ForgeVersion;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import totelumarpinades.registries.api.Platform;

import java.nio.file.Path;

final class PlatformImpl implements Platform {
    @Override
    public String loader() {
        return "forge";
    }

    @Override
    public String minecraftVersion() {
        return /*? if >=1.8 {*/ForgeVersion.mcVersion/*?} else {*//*Loader.MC_VERSION*//*?}*/;
    }

    @Override
    public boolean isClient() {
        return FMLCommonHandler.instance().getSide().isClient();
    }

    @Override
    public boolean isDevelopment() {
        return Boolean.TRUE.equals(Launch.blackboard.get("fml.deobfuscatedEnvironment"));
    }

    @Override
    public boolean isModLoaded(String modId) {
        return Loader.isModLoaded(modId);
    }

    @Override
    public Path configDir() {
        return Loader.instance().getConfigDir().toPath();
    }
}