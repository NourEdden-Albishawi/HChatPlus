# HChatPlus

A simple, lightweight, and feature-rich chat management plugin for Paper Minecraft servers.

## Features

*   **Chat Filtering:** Censor unwanted words in chat.
*   **Player Highlighting:** Mention players in chat to get their attention with a sound notification.
*   **Automated Messages:** Broadcast messages to all players at configurable intervals.
*   **Easy Configuration:** All features are fully configurable through YAML files.
*   **Reload Command:** Reload the plugin's configuration without restarting the server.

## Commands

*   `/hchatplus` (alias: `/hcp`) - Displays plugin information.
*   `/hcp reload` - Reloads the plugin's configuration.

## Permissions

*   `hchatplus.reload` - Allows a player to use the `/hcp reload` command.

## Configuration

The plugin generates two configuration files in the `plugins/HChatPlus` directory:

*   `settings.yml`: Contains settings for chat filtering and player highlighting.
*   `automessages.yml`: Contains the messages to be broadcasted automatically.

## Building from Source

To build the project from source, you will need:

*   Java 17 or higher
*   Apache Maven

Clone the repository and run the following command in the project's root directory:

```
mvn clean install
```

The compiled JAR file will be located in the `target` directory.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
