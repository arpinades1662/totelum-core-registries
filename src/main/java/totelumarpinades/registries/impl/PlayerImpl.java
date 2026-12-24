package totelumarpinades.registries.impl;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import totelumarpinades.registries.api.PlayerRef;

import java.util.UUID;

final class PlayerImpl implements PlayerRef {
    private final Player player;

    PlayerImpl(Player player) {
        this.player = player;
    }

    @Override
    public String name() {
        return player.getScoreboardName();
    }

    @Override
    public UUID uuid() {
        return player.getUUID();
    }

    @Override
    public void sendMessage(String text) {
        send(Texts.plain(text));
    }

    @Override
    public void sendTranslated(String key, Object... args) {
        send(Texts.translated(key, args));
    }

    private void send(Component text) {
        //? if >=26.1 {
        /*player.sendSystemMessage(text);
        *///?} else {
        player.displayClientMessage(text, false);
        //?}
    }

    @Override
    public Object raw() {
        return player;
    }
}