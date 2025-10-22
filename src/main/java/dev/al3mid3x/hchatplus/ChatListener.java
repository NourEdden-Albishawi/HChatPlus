package dev.al3mid3x.hchatplus;

import dev.al3mid3x.hchatplus.config.SettingsConfig;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.regex.Pattern;

public class ChatListener implements Listener {

    private final HChatPlus plugin;
    private final SettingsConfig config;

    public ChatListener(HChatPlus plugin) {
        this.plugin = plugin;
        this.config = plugin.getSettingsConfig();
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        String originalMessage = event.getMessage();

        String filteredMessage = originalMessage;
        for (String word : config.FILTERED_WORDS) {
            Pattern filterPattern = Pattern.compile("(?<!\\S)" + Pattern.quote(word) + "(?!\\S)", Pattern.CASE_INSENSITIVE);
            filteredMessage = filterPattern.matcher(filteredMessage).replaceAll("****");
        }

        if (config.HIGHLIGHT_ENABLED) {
            event.getRecipients().clear();
            String messagePrefix = sender.getDisplayName() + ChatColor.RESET + ": ";

            for (Player recipient : plugin.getServer().getOnlinePlayers()) {
                Pattern highlightPattern = Pattern.compile("(?<!\\S)" + Pattern.quote(recipient.getName()) + "(?!\\S)", Pattern.CASE_INSENSITIVE);

                if (highlightPattern.matcher(filteredMessage).find()) {
                    String prefix = ChatColor.translateAlternateColorCodes('&', config.HIGHLIGHT_PREFIX);
                    String highlighted = highlightPattern.matcher(filteredMessage)
                            .replaceAll(prefix + "$0" + ChatColor.WHITE);

                    recipient.sendMessage(messagePrefix + highlighted);

                    if (config.HIGHLIGHT_SOUND_ENABLED) {
                        Sound sound = config.getHighlightSound();
                        if (sound != null) {
                            plugin.getServer().getScheduler().runTask(plugin, () -> {
                                recipient.playSound(
                                        recipient.getLocation(),
                                        sound,
                                        (float) config.HIGHLIGHT_SOUND_VOLUME,
                                        (float) config.HIGHLIGHT_SOUND_PITCH
                                );
                            });
                        }
                    }
                } else {
                    recipient.sendMessage(messagePrefix + ChatColor.WHITE + filteredMessage);
                }
            }
        } else {
            event.setMessage(filteredMessage);
        }
    }
}