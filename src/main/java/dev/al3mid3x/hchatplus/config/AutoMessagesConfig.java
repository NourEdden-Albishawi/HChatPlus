package dev.al3mid3x.hchatplus.config;

import dev.al3mid3x.hchatplus.HChatPlus;
import lib.homies.framework.HomiesLib;
import lib.homies.framework.config.annotations.ConfigFile;
import lib.homies.framework.config.annotations.ConfigKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ConfigFile(fileName = "automessages.yml", path = "messages")
public class AutoMessagesConfig {

    @ConfigKey(path = "auto_messages", comment = "Define your automatic messages here. Each key is a unique message ID.")
    public ConfigurationSection rawAutoMessages = new MemoryConfiguration();

    private transient Map<String, AutoMessageEntry> parsedAutoMessages = new HashMap<>();

    public AutoMessagesConfig() {
        ConfigurationSection defaultMessage = rawAutoMessages.createSection("defaultWelcomeMessage");
        defaultMessage.set("timeInSeconds", 60);
        defaultMessage.set("repeat", true);
        defaultMessage.set("message", List.of(
                "&aThis is a default auto-message!",
                "&bIt repeats every 1 minute."
        ));
    }

    public Map<String, AutoMessageEntry> getAutoMessages() {
        if (parsedAutoMessages.isEmpty() && rawAutoMessages != null) {
            for (String messageId : rawAutoMessages.getKeys(false)) {
                ConfigurationSection messageSection = rawAutoMessages.getConfigurationSection(messageId);

                if (messageSection != null) {
                    AutoMessageEntry entryObject = new AutoMessageEntry();

                    entryObject.setTimeInSeconds(messageSection.getLong("timeInSeconds"));
                    entryObject.setRepeat(messageSection.getBoolean("repeat"));
                    entryObject.setMessage(messageSection.getStringList("message"));

                    parsedAutoMessages.put(messageId, entryObject);
                }
            }
        }
        return parsedAutoMessages;
    }

    public void initialize(){
        HChatPlus plugin = HChatPlus.getPlugin();

        List<AutoMessageEntry> messageEntries = getAutoMessages().values().stream().toList();
        plugin.getLogger().info("Scheduling " + messageEntries.size() + " auto-message tasks...");

        for (AutoMessageEntry entry : messageEntries) {
            if (entry.isRepeat()) {
                long timeInSeconds = entry.getTimeInSeconds();
                long periodInTicks = timeInSeconds * 20L;

                if (periodInTicks <= 0) {
                    plugin.getLogger().warning("Skipping auto-message with invalid period: " + timeInSeconds + " seconds.");
                    continue;
                }

                HomiesLib.getSchedulerService().task()
                        .async()
                        .run(() -> {
                            for (String message : entry.getMessage()) {
                                HomiesLib.getMessageUtils().broadcast(message);
                            }
                        })
                        .repeat(periodInTicks)
                        .start();

                plugin.getLogger().info("Scheduled message task to run every " + timeInSeconds + " seconds (" + periodInTicks + " ticks).");
            }
        }
    }
}