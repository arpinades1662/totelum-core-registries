package totelumarpinades.registries.impl;

import net.minecraft.SharedConstants;
import totelumarpinades.registries.api.Platform;

import java.nio.file.Path;

//? if fabric {
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
//?} elif forge {
/*import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
*///?} else {
/*import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
*///?}

final class PlatformImpl implements Platform {
    @Override
    public String loader() {
        //? if fabric {
        return "fabric";
        //?} elif forge {
        /*return "forge";
        *///?} else {
        /*return "neoforge";
        *///?}
    }

    @Override
    public String minecraftVersion() {
        //? if >=1.21.6 {
        /*return SharedConstants.getCurrentVersion().name();
        *///?} else {
        return SharedConstants.getCurrentVersion().getName();
        //?}
    }

    @Override
    public boolean isClient() {
        //? if fabric {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
        //?} elif neoforge && >=1.21.9 {
        /*return FMLEnvironment.getDist().isClient();
        *///?} else {
        /*return FMLEnvironment.dist.isClient();
        *///?}
    }

    @Override
    public boolean isDevelopment() {
        //? if fabric {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
        //?} elif neoforge && >=1.21.9 {
        /*return !FMLEnvironment.isProduction();
        *///?} elif forge && <1.16.4 {
        /*return !"srg".equals(FMLEnvironment.naming);
        *///?} else {
        /*return !FMLEnvironment.production;
        *///?}
    }

    @Override
    public boolean isModLoaded(String modId) {
        //? if fabric {
        return FabricLoader.getInstance().isModLoaded(modId);
        //?} elif forge && >=26.1 {
        /*return ModList.isLoaded(modId);
        *///?} else {
        /*return ModList.get().isLoaded(modId);
        *///?}
    }

    @Override
    public Path configDir() {
        //? if fabric {
        return FabricLoader.getInstance().getConfigDir();
        //?} else {
        /*return FMLPaths.CONFIGDIR.get();
        *///?}
    }
}