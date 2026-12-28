package com.melo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.client.ClientCommandHandler;

/** Client-only /keystrokes command. */
public final class KeystrokesCommand extends CommandBase {
    @Override public String getName() { return "keystrokes"; }
    @Override public String getUsage(ICommandSender sender) { return "/keystrokes"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        Minecraft.getMinecraft().displayGuiScreen(new KeystrokesSettingsScreen(MeloClient.getKeystrokesHud()));
    }
    public static void register() {
        ClientCommandHandler.instance.registerCommand(new KeystrokesCommand());
    }
}
