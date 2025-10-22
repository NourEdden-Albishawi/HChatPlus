package dev.al3mid3x.hchatplus.commands;

import dev.al3mid3x.hchatplus.HChatPlus;
import lib.homies.framework.command.annotations.Command;
import lib.homies.framework.command.annotations.SubCommand;
import lib.homies.framework.command.annotations.TabComplete;
import lib.homies.framework.command.interfaces.CommandSender;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

/**
 * This is the "Hub" command class for HChatPlus.
 * It handles the base /hchatplus command and all of its subcommands.
 */
@Command(
        name = "hchatplus",
        description = "The main command for the HChatPlus plugin.",
        aliases = {"hcp"}, playerOnly = true
)
public class HChatPlusCommand {

    private final HChatPlus plugin;

    public HChatPlusCommand(HChatPlus plugin) {
        this.plugin = plugin;
    }

    /**
     * This is the default method that runs for /hchatplus.
     * It has no @SubCommand annotation. The processor should pick this up as the default.
     * The (CommandSender, String[]) signature is a very standard pattern.
     */
    @SubCommand("")
    public void execute(CommandSender sender, String[] args) {
        sender.sendMessage(ChatColor.GOLD + "--- HChatPlus v" + plugin.getDescription().getVersion() + " ---");
        sender.sendMessage(ChatColor.YELLOW + "/hcp reload" + ChatColor.GRAY + " - Reloads the plugin's configuration.");
    }

    /**
     * This method handles the "reload" subcommand.
     */
    @SubCommand(
            value = "reload",
            permission = "hchatplus.reload",
            permissionMessage = "&cYou do not have permission to use this command."
    )
    public void executeReload(CommandSender sender, String[] args) {
        try {
            plugin.reloadPluginConfig();
            sender.sendMessage(ChatColor.GREEN + "HChatPlus configuration has been reloaded successfully!");
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "An error occurred while reloading the configuration. Check the console.");
            plugin.getLogger().severe("Failed to reload configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * This provides tab completion for the subcommands using a standard signature.
     * The @TabComplete annotation tells the processor to use this method.
     *
     * @return A list of subcommand names.
     */
    @TabComplete
    public List<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return List.of("reload");
        }
        return new ArrayList<>();
    }
}