package totelumarpinades.registries.impl;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import totelumarpinades.registries.api.PlayerRef;

import java.util.UUID;

final class PlayerImpl implements PlayerRef {
    private final EntityPlayer player;

    PlayerImpl(EntityPlayer player) {
        this.player = player;
    }

    @Override
    public String name() {
        return player.getName();
    }

    @Override
    public UUID uuid() {
        return player.getUniqueID();
    }

    @Override
    public void sendMessage(String text) {
        player.sendMessage(new TextComponentString(text));
    }

    @Override
    public void sendTranslated(String key, Object... args) {
        player.sendMessage(new TextComponentTranslation(key, args));
    }

    @Override
    public Object raw() {
        return player;
    }
}