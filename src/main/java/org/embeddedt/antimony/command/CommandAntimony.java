package org.embeddedt.antimony.command;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import org.embeddedt.antimony.config.AntimonyConfig;
import org.embeddedt.antimony.gui.AntimonyConfigScreen;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Client command used to inspect and toggle Antimony options without leaving the game.
 */
public class CommandAntimony extends CommandBase {
    public static void register() {
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new CommandAntimony());
    }

    @Override
    public String getName() {
        return "antimony";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/antimony [status|config|toggle <option>|threads <count>|reload]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "status", "config", "toggle", "threads", "reload");
        }
        if (args.length == 2 && "toggle".equals(args[0])) {
            return getListOfStringsMatchingLastWord(args, "fastChunkCache", "fastChunkMeshing", "entityCulling", "particleCulling", "leavesCulling");
        }
        return Collections.emptyList();
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0 || "status".equalsIgnoreCase(args[0])) {
            sender.sendMessage(status());
            return;
        }
        String action = args[0].toLowerCase();
        if ("config".equals(action)) {
            Minecraft mc = Minecraft.getMinecraft();
            mc.addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    GuiScreen parent = mc.currentScreen instanceof GuiChat ? null : mc.currentScreen;
                    mc.displayGuiScreen(new AntimonyConfigScreen(parent));
                }
            });
            return;
        }
        if ("reload".equals(action)) {
            AntimonyConfig.reload();
            sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Antimony config reloaded."));
            return;
        }
        if ("toggle".equals(action) && args.length >= 2) {
            if (AntimonyConfig.toggle(args[1])) {
                sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Toggled " + args[1] + " -> " + describe(args[1])));
            } else {
                sender.sendMessage(new TextComponentString(TextFormatting.RED + "Unknown option: " + args[1]));
            }
            return;
        }
        if ("threads".equals(action) && args.length >= 2) {
            try {
                int value = Integer.parseInt(args[1]);
                if (AntimonyConfig.setInt("chunkBuilderThreads", value)) {
                    sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Chunk builder threads set to " + value + " (takes effect on world reload)."));
                } else {
                    sender.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid thread count."));
                }
            } catch (NumberFormatException e) {
                sender.sendMessage(new TextComponentString(TextFormatting.RED + "Not a number: " + args[1]));
            }
            return;
        }
        sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + getUsage(sender)));
    }

    private static String describe(String key) {
        switch (key) {
            case "fastChunkCache": return String.valueOf(AntimonyConfig.fastChunkCache);
            case "fastChunkMeshing": return String.valueOf(AntimonyConfig.fastChunkMeshing);
            case "entityCulling": return String.valueOf(AntimonyConfig.entityCulling);
            case "particleCulling": return String.valueOf(AntimonyConfig.particleCulling);
            case "leavesCulling": return String.valueOf(AntimonyConfig.leavesCulling);
            case "chunkBuilderThreads": return String.valueOf(AntimonyConfig.chunkBuilderThreads);
            default: return "?";
        }
    }

    private static TextComponentString status() {
        StringBuilder builder = new StringBuilder();
        builder.append(TextFormatting.GOLD).append("Antimony ").append(TextFormatting.GRAY).append("1.12.2\n");
        builder.append(TextFormatting.WHITE).append("fastChunkCache: ").append(TextFormatting.GREEN).append(AntimonyConfig.fastChunkCache).append('\n');
        builder.append(TextFormatting.WHITE).append("fastChunkMeshing: ").append(TextFormatting.GREEN).append(AntimonyConfig.fastChunkMeshing).append('\n');
        builder.append(TextFormatting.WHITE).append("entityCulling: ").append(TextFormatting.GREEN).append(AntimonyConfig.entityCulling).append('\n');
        builder.append(TextFormatting.WHITE).append("particleCulling: ").append(TextFormatting.GREEN).append(AntimonyConfig.particleCulling).append('\n');
        builder.append(TextFormatting.WHITE).append("leavesCulling: ").append(TextFormatting.GREEN).append(AntimonyConfig.leavesCulling).append('\n');
        builder.append(TextFormatting.WHITE).append("chunkBuilderThreads: ").append(TextFormatting.GREEN)
                .append(AntimonyConfig.chunkBuilderThreads == 0 ? "auto" : String.valueOf(AntimonyConfig.chunkBuilderThreads));
        return new TextComponentString(builder.toString());
    }
}
