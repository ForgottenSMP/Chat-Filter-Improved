package a4.papers.chatfilter.chatfilter.shared;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;

import a4.papers.chatfilter.chatfilter.ChatFilter;

public class DiscordWebhookNotifier {

    private final ChatFilter chatFilter;
    private final HttpClient httpClient;

    public DiscordWebhookNotifier(ChatFilter chatFilter) {
        this.chatFilter = chatFilter;
        this.httpClient = HttpClient.newHttpClient();
    }

    public void send(Types type, Player player, String source, String caughtText, String[] caughtTerms, String regexUsed) {
        if (!chatFilter.isDiscordWebhookEnabledFor(source)) {
            return;
        }
        if (type == Types.NOTYPE) {
            return;
        }
        String webhookUrl = chatFilter.discordWebhookUrl;
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return;
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(webhookUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(buildPayload(type, player, source, caughtText, caughtTerms, regexUsed)))
                    .build();
            httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                    .exceptionally(throwable -> {
                        chatFilter.logMsg("[ChatFilter] Failed to send Discord webhook: " + throwable.getMessage());
                        return null;
                    });
        } catch (IllegalArgumentException exception) {
            chatFilter.logMsg("[ChatFilter] Invalid Discord webhook URL configured.");
        }
    }

    private String buildPayload(Types type, Player player, String source, String caughtText, String[] caughtTerms, String regexUsed) {
        List<String> fields = new ArrayList<>();
        fields.add(field("Player", player.getName(), true));
        fields.add(field("Context", source, true));
        fields.add(field("Type", type.id, true));
        fields.add(field("Caught Content", truncate(caughtText, 1024), false));
        if (chatFilter.discordWebhookIncludeCaughtTerms && caughtTerms != null && caughtTerms.length > 0) {
            fields.add(field("Matched Terms", truncate(String.join(", ", caughtTerms), 1024), false));
        }
        if (chatFilter.discordWebhookIncludeRegex && regexUsed != null && !regexUsed.isBlank()) {
            fields.add(field("Regex", truncate(regexUsed, 1024), false));
        }
        String footerText = chatFilter.discordWebhookFooter;
        if (footerText == null || footerText.isBlank()) {
            footerText = "ChatFilter";
        }
        String username = chatFilter.discordWebhookUsername;
        if (username == null || username.isBlank()) {
            username = "ChatFilter";
        }
        StringBuilder payload = new StringBuilder();
        payload.append("{");
        payload.append("\"username\":\"").append(escape(username)).append("\",");
        if (chatFilter.discordWebhookAvatarUrl != null && !chatFilter.discordWebhookAvatarUrl.isBlank()) {
            payload.append("\"avatar_url\":\"").append(escape(chatFilter.discordWebhookAvatarUrl)).append("\",");
        }
        payload.append("\"embeds\":[{");
        payload.append("\"title\":\"").append(escape("Filter catch detected")).append("\",");
        payload.append("\"description\":\"").append(escape(player.getName() + " triggered the " + type.id + " filter in " + source + ".")).append("\",");
        payload.append("\"color\":").append(chatFilter.discordWebhookColor).append(",");
        payload.append("\"timestamp\":\"").append(Instant.now().toString()).append("\",");
        payload.append("\"footer\":{\"text\":\"").append(escape(footerText)).append("\"},");
        payload.append("\"fields\":[");
        payload.append(String.join(",", fields));
        payload.append("]}]}");
        return payload.toString();
    }

    private String field(String name, String value, boolean inline) {
        return "{\"name\":\"" + escape(name) + "\",\"value\":\"" + escape(value) + "\",\"inline\":" + inline + "}";
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }

    private String escape(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            switch (current) {
                case '\\' -> escaped.append("\\\\");
                case '"' -> escaped.append("\\\"");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (current < 32) {
                        escaped.append(String.format("\\u%04x", (int) current));
                    } else {
                        escaped.append(current);
                    }
                }
            }
        }
        return escaped.toString();
    }
}
