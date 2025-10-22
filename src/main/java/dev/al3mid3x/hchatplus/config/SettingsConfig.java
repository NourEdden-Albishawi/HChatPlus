package dev.al3mid3x.hchatplus.config;

import dev.al3mid3x.hchatplus.HChatPlus;
import lib.homies.framework.config.annotations.ConfigFile;
import lib.homies.framework.config.annotations.ConfigKey;
import org.bukkit.Sound; // Import the Sound class

import java.util.List;

@ConfigFile(fileName = "settings.yml")
public class SettingsConfig {
    @ConfigKey(path = "auto_messages.enabled", comment = "Set to true to enable auto-messages feature entirely.")
    public boolean AUTO_MESSAGES_ENABLED = true;

    @ConfigKey(path = "highlight.enabled")
    public boolean HIGHLIGHT_ENABLED = true;

    @ConfigKey(path = "highlight.prefix", comment = "The prefix to add before a player's name when they are mentioned. Use '&' for color codes.")
    public String HIGHLIGHT_PREFIX = "&6&o@";

    @ConfigKey(path = "highlight.sound.enabled", comment = "Set to true to play a sound for a player when they are mentioned.")
    public boolean HIGHLIGHT_SOUND_ENABLED = true;

    @ConfigKey(path = "highlight.sound.name", comment = "The sound to play. A list of sounds can be found here: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Sound.html")
    public String HIGHLIGHT_SOUND_NAME = "BLOCK_NOTE_BLOCK_PLING";

    @ConfigKey(path = "highlight.sound.volume", comment = "The volume of the sound (e.g., 1.0 is normal volume).")
    public double HIGHLIGHT_SOUND_VOLUME = 1.0;

    @ConfigKey(path = "highlight.sound.pitch", comment = "The pitch of the sound (e.g., 1.0 is normal pitch).")
    public double HIGHLIGHT_SOUND_PITCH = 1.2;

    @ConfigKey(path = "filtered_words")
    public List<String> FILTERED_WORDS = List.of("badword1", "badword2");

    /**
     * Safely gets the Sound enum from the sound name in the config.
     * @return The Sound enum, or null if the name is invalid.
     */
    public Sound getHighlightSound() {
        try {
            return Sound.valueOf(HIGHLIGHT_SOUND_NAME.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Log a warning to the console if the sound name is bad
            HChatPlus.getPlugin().getLogger().warning("Invalid sound name in settings.yml: '" + HIGHLIGHT_SOUND_NAME + "'");
            return null;
        }
    }
}