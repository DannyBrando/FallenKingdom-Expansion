package fr.fallenkingdom.fallenKingdomExpansion.utils;

import fr.fallenkingdom.fallenKingdomExpansion.FK;
import org.bukkit.Bukkit;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.UUID;

public class DiscordWebhook {

    private static final String WEBHOOK_URL = "https://discord.com/api/webhooks/1579967612060835910/cc2cZGwwWzzgNLdjdfeAbCiUuxa1Ohzuyk9QsYaA6OcH8osc5b-0xZXCzLk2LaFsT0A3";
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    /**
     * Sends a bug report or idea suggestion asynchronously to the configured Discord webhook.
     */
    public static void sendReport(UUID playerUuid, String playerName, String category, String message) {
        Bukkit.getScheduler().runTaskAsynchronously(FK.plugin, () -> {
            boolean isBug = category.equalsIgnoreCase("BUG");
            // Red for bugs (#E74C3C = 15158332), Gold for suggestions (#F1C40F = 15844367)
            int color = isBug ? 15158332 : 15844367;
            String title = isBug ? "🐛 Nouveau Bug Signalé" : "💡 Nouvelle Suggestion";
            String avatarUrl = "https://mc-heads.net/avatar/" + playerName;

            String sanitizedMessage = message
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "");

            String jsonPayload = """
                {
                  "username": "FallenKingdom Reports",
                  "embeds": [
                    {
                      "title": "%s",
                      "color": %d,
                      "timestamp": "%s",
                      "author": {
                        "name": "%s",
                        "icon_url": "%s"
                      },
                      "fields": [
                        {
                          "name": "Catégorie",
                          "value": "`%s`",
                          "inline": true
                        },
                        {
                          "name": "Joueur",
                          "value": "%s",
                          "inline": true
                        },
                        {
                          "name": "Message",
                          "value": "%s",
                          "inline": false
                        }
                      ],
                      "footer": {
                        "text": "FallenKingdom Expansion (%s)"
                      }
                    }
                  ]
                }
                """.formatted(
                    title,
                    color,
                    Instant.now().toString(),
                    playerName,
                    avatarUrl,
                    category.toUpperCase(),
                    playerName,
                    sanitizedMessage,
                    playerUuid.toString()
            );

            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(WEBHOOK_URL))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                        .build();

                HttpResponse<Void> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    FK.plugin.getLogger().warning("Discord webhook returned HTTP " + response.statusCode());
                }
            } catch (Exception e) {
                FK.plugin.getLogger().warning("Impossible d'envoyer le webhook Discord : " + e.getMessage());
            }
        });
    }
}
