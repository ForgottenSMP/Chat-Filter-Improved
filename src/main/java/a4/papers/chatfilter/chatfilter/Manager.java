package a4.papers.chatfilter.chatfilter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class Manager {

    ChatFilter chatFilter;
    private static final Pattern HEX_PATTERN = Pattern.compile("&#" + "([A-Fa-f0-9]{6})");

    public Manager(ChatFilter instance) {
        chatFilter = instance;
    }

    public static final char COLOR_CHAR = '\u00A7';

    public boolean supported(String string) {
        boolean statement = false;
        switch (string.toLowerCase()) {
            case "hex":
                statement = atLeastLegacyMinor(16);
                break;
            case "text-component":
                statement = atLeastLegacyMinor(12);
                break;
        }
        return statement;
    }

    /**
     * Feature gate for the two capabilities this plugin cares about (hex colours: 1.16+,
     * clickable text components: 1.12+).
     * <p>
     * Minecraft 26.2 dropped the legacy {@code 1.x.y} scheme for calendar versioning, so
     * {@code getBukkitVersion()} now reads like {@code 26.2-...} instead of {@code 1.21.11-...}.
     * The old code read the second dot-separated segment as the "minor" (21 on 1.21.11, but 2 on
     * 26.2), which silently reported both features as unsupported on the new scheme.
     */
    private boolean atLeastLegacyMinor(int legacyMinor) {
        String[] parts = Bukkit.getBukkitVersion().split("[.\\-]");
        try {
            if (Integer.parseInt(parts[0]) > 1) {
                // Calendar versioning (26.2 and newer) - long past every 1.x feature gate.
                return true;
            }
            return parts.length > 1 && Integer.parseInt(parts[1]) >= legacyMinor;
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Unrecognised version string: assume a modern server, matching plugin.yml api-version.
            return true;
        }
    }

    public static String colorStringHex(String msg) {
        Matcher matcher = HEX_PATTERN.matcher(msg);
        StringBuilder buffer = new StringBuilder(msg.length() + 4 * 8);
        int lastEnd = 0;
        while (matcher.find()) {
            buffer.append(msg, lastEnd, matcher.start());
            String group = matcher.group(1);
            buffer.append(COLOR_CHAR).append("x")
                    .append(COLOR_CHAR).append(group.charAt(0)).append(COLOR_CHAR).append(group.charAt(1))
                    .append(COLOR_CHAR).append(group.charAt(2)).append(COLOR_CHAR).append(group.charAt(3))
                    .append(COLOR_CHAR).append(group.charAt(4)).append(COLOR_CHAR).append(group.charAt(5));
            lastEnd = matcher.end();
        }
        buffer.append(msg.substring(lastEnd));
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}
