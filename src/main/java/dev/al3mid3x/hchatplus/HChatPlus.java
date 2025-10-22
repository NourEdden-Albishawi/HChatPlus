package dev.al3mid3x.hchatplus;

import dev.al3mid3x.hchatplus.config.AutoMessageEntry;
import dev.al3mid3x.hchatplus.config.AutoMessagesConfig;
import dev.al3mid3x.hchatplus.config.SettingsConfig;
import lib.homies.framework.HomiesLib;
import lib.homies.framework.spigot.SpigotPluginContext;
import lib.homies.framework.spigot.command.SpigotCommandManager;
import lib.homies.framework.spigot.config.SpigotConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class HChatPlus extends JavaPlugin {

    private static HChatPlus plugin;

    private SpigotPluginContext pluginContext;
    private SpigotConfigManager configManager;
    private SettingsConfig settingsConfig;
    private AutoMessagesConfig autoMessagesConfig;

    @Override
    public void onEnable() {
        plugin = this;
        this.pluginContext = new SpigotPluginContext(this);
        this.configManager = new SpigotConfigManager();

        loadAndScheduleAll();
        new SpigotCommandManager(this).registerAllCommands();

        getServer().getPluginManager().registerEvents(new ChatListener(this), this);

        getLogger().info("HChatPlus has been enabled successfully!");
    }

    @Override
    public void onDisable() {
        cancelAutoMessageTasks();
        getLogger().info("HChatPlus has been disabled and tasks have been cancelled.");
    }


    public void reloadPluginConfig() {
        getLogger().info("Reloading HChatPlus configuration...");
        loadAndScheduleAll();
        getLogger().info("HChatPlus configuration reloaded successfully.");
    }


    private void loadAndScheduleAll() {
        cancelAutoMessageTasks();

        try {
            this.settingsConfig = configManager.loadConfig(this.pluginContext, SettingsConfig.class).join();
            getLogger().info("Settings.yml loaded successfully!");
        } catch (Exception e) {
            getLogger().severe("FATAL: Could not load settings.yml. The plugin will not function correctly.");
            return;
        }

        if (settingsConfig.AUTO_MESSAGES_ENABLED) {
            getLogger().info("Auto-messages are enabled. Loading configuration and scheduling tasks...");
            try {
                this.autoMessagesConfig = configManager.loadConfig(this.pluginContext, AutoMessagesConfig.class).join();
                getLogger().info("AutoMessages.yml loaded successfully!");
            } catch (Exception e) {
                getLogger().severe("Could not load automessages.yml. Auto-messages will be disabled.");
                this.autoMessagesConfig = null;
            }
            scheduleAutoMessageTasks();
        } else {
            getLogger().info("Auto-messages are disabled in settings.yml. Skipping task scheduling.");
            this.autoMessagesConfig = null;
        }
    }

    private void scheduleAutoMessageTasks() {
        if (!settingsConfig.AUTO_MESSAGES_ENABLED || autoMessagesConfig == null) {
            return;
        }

        Map<String, AutoMessageEntry> messages = autoMessagesConfig.getAutoMessages();
        getLogger().info("Scheduling " + messages.size() + " auto-message tasks...");

        for (AutoMessageEntry entry : messages.values()) {
            if (entry.isRepeat()) {
                long timeInSeconds = entry.getTimeInSeconds();
                if (timeInSeconds <= 0) {
                    getLogger().warning("Skipping auto-message with invalid period: " + timeInSeconds + " seconds.");
                    continue;
                }

                long periodInTicks = timeInSeconds * 20L;

                HomiesLib.getSchedulerService().task()
                        .group("auto-messages")
                        .async()
                        .run(() -> {
                            for (String message : entry.getMessage()) {
                                HomiesLib.getMessageUtils().broadcast(message);
                            }
                        })
                        .repeat(periodInTicks)
                        .start();
            }
        }
    }

    private void cancelAutoMessageTasks() {
        HomiesLib.getSchedulerService().cancelGroup("auto-messages");
        getLogger().info("Cancelled all tasks in the 'auto-messages' group.");
    }

    public static HChatPlus getPlugin() {
        return plugin;
    }

    public SettingsConfig getSettingsConfig() {
        return settingsConfig;
    }

    public AutoMessagesConfig getAutoMessagesConfig() {
        return autoMessagesConfig;
    }
}