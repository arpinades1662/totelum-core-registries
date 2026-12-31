package totelumarpinades.registries.impl;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import totelumarpinades.registries.api.CommandSpec;
import totelumarpinades.registries.api.PlayerRef;
import totelumarpinades.registries.api.WorldRef;

import java.util.List;

final class ServerCommand extends CommandBase {
    private final CommandSpec spec;

    ServerCommand(CommandSpec spec) {
        this.spec = spec;
    }

    @Override
    public String getName() {
        return spec.name();
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/" + spec.name();
    }

    @Override
    public int getRequiredPermissionLevel() {
        return spec.permission();
    }

    @Override
    //? if >=1.9 {
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return spec.permission() == 0 || super.checkPermission(server, sender);
    //?} else {
    /*public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return spec.permission() == 0 || super.canCommandSenderUseCommand(sender);
    *///?}
    }

    @Override
    /*? if >=1.9 {*/public void execute(MinecraftServer server, ICommandSender sender, String[] args)/*?} else {*//*public void processCommand(ICommandSender sender, String[] args)*//*?}*/ {
        spec.action().run(new CommandSpec.Call() {
            @Override
            public String sender() {
                return sender.getName();
            }

            @Override
            public PlayerRef player() {
                return sender.getCommandSenderEntity() instanceof EntityPlayer
                        ? new PlayerImpl((EntityPlayer) sender.getCommandSenderEntity()) : null;
            }

            @Override
            public WorldRef world() {
                return new WorldImpl(sender.getEntityWorld());
            }

            @Override
            public List<String> args() {
                return CommandSpec.split(String.join(" ", args));
            }

            @Override
            public void reply(String text) {
                sender.sendMessage(new TextComponentString(text));
            }

            @Override
            public void fail(String text) {
                TextComponentString message = new TextComponentString(text);
                message.getStyle().setColor(TextFormatting.RED);
                sender.sendMessage(message);
            }
        });
    }
}