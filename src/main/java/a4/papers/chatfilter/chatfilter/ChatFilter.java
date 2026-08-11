package a4.papers.chatfilter.chatfilter;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerEditBookEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import com.github.Anon8281.universalScheduler.UniversalScheduler;
import com.github.Anon8281.universalScheduler.scheduling.schedulers.TaskScheduler;

import a4.papers.chatfilter.chatfilter.commands.ClearChatCommand;
import a4.papers.chatfilter.chatfilter.commands.CommandHandler;
import a4.papers.chatfilter.chatfilter.commands.CommandMain;
import a4.papers.chatfilter.chatfilter.commands.TabComplete;
import a4.papers.chatfilter.chatfilter.events.AnvilListener;
import a4.papers.chatfilter.chatfilter.events.BooksListener;
import a4.papers.chatfilter.chatfilter.events.CapsChatListener;
import a4.papers.chatfilter.chatfilter.events.ChatDelayListener;
import a4.papers.chatfilter.chatfilter.events.CommandListener;
import a4.papers.chatfilter.chatfilter.events.PauseChat;
import a4.papers.chatfilter.chatfilter.events.RepeatCharListener;
import a4.papers.chatfilter.chatfilter.events.SignListener;
import a4.papers.chatfilter.chatfilter.events.SwearChatListener;
import a4.papers.chatfilter.chatfilter.shared.DiscordWebhookNotifier;
import a4.papers.chatfilter.chatfilter.shared.ChatFilters;
import a4.papers.chatfilter.chatfilter.shared.FilterWrapper;
import a4.papers.chatfilter.chatfilter.shared.Types;
import a4.papers.chatfilter.chatfilter.shared.UnicodeWrapper;
import a4.papers.chatfilter.chatfilter.shared.lang.LangManager;
import a4.papers.chatfilter.chatfilter.shared.regexHandler.LoadFilters;
import a4.papers.chatfilter.chatfilter.shared.regexHandler.RegexpGenerator;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

@SuppressWarnings("deprecation")
public class ChatFilter extends JavaPlugin {

    private static TaskScheduler scheduler;
    private static ChatFilter instance;
    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    public ConsoleCommandSender consoleSender = Bukkit.getConsoleSender();
    public ChatFilter chatFilter;
    public ChatFilters chatFilters;
    public CommandHandler commandHandler;
    public LangManager langManager;
    public LoadFilters loadFilters;
    public FilterWrapper filterWrapper;
    public UnicodeWrapper unicodeWrapper;
    public RegexpGenerator regexpGenerator;
    public Manager manager;
    public DiscordWebhookNotifier discordWebhookNotifier;
    public List<Pattern> wordRegexPattern = new ArrayList<>();
    public List<Pattern> advertRegexPattern = new ArrayList<>();
    public Map<String, FilterWrapper> regexWords;
    public Map<String, FilterWrapper> regexAdvert;
    public Map<String, UnicodeWrapper> unicodeBlacklist;
    public List<String> byPassWords;
    public List<String> byPassDNS;
    public List<String> defaultWordAction;
    public List<String> defaultIPAction;
    public List<String> unicodeWhitelist;

    public int capsAmount;
    public boolean CommandsOnSwearEnabled;
    public boolean CommandsOnAdvertisesEnabled;
    public boolean antiRepeatEnabled;
    public boolean cancelChat;
    public boolean CommandsOnSwearAndAdvertisesEnabled;
    public boolean settingsAllowURL;
    public boolean settingsBlockFancyChat;
    public boolean settingsBlockCustomSybols;
    public boolean CommandsOnFontEnabled;
    public boolean deCap;
    public boolean chatPause = false;
    public boolean cmdCheck;
    public boolean enableLeetSpeak;
    public boolean antiSpamEnabled;
    public boolean defaultIPEnabled;
    public boolean defaultIPWarnStaff;
    public boolean defaultIPWarnPlayer;
    public boolean defaultIPWarnConsole;
    public boolean defaultIPCancelChatCancel;
    public boolean defaultIPCancelReplace;
    public boolean defaultWordEnabled;
    public boolean defaultWordWarnStaff;
    public boolean defaultWordWarnPlayer;
    public boolean defaultWordWarnConsole;
    public boolean defaultWordCancelChatCancel;
    public boolean defaultWordCancelReplace;
    public boolean perWordOptionsEnable;
    public boolean discordWebhookEnabled;
    public boolean discordWebhookChatEnabled;
    public boolean discordWebhookCommandEnabled;
    public boolean discordWebhookSignEnabled;
    public boolean discordWebhookBookEnabled;
    public boolean discordWebhookAnvilEnabled;
    public boolean discordWebhookIncludeRegex;
    public boolean discordWebhookIncludeCaughtTerms;

    public int antiSpamReplaceAmount;
    public int repeatDelay;
    public int discordWebhookColor;

    public String defaultWordCancelReplaceWith;
    public String defaultIPCancelReplaceWith;
    public String CommandsOnSwearCommand;
    public String CommandsOnAdvertisesCommand;
    public String CommandsOnSwearAndAdvertisesCommand;
    public String CommandsOnFontCommand;
    public String settingsSwearHighLight;
    public String percentage;
    public String cancelChatReplace;
    public String URL_REGEX;
    public String perWordOptionsString;
    public String discordWebhookUrl;
    public String discordWebhookUsername;
    public String discordWebhookAvatarUrl;
    public String discordWebhookFooter;

    public Pattern antiSpamPattern;
    public Pattern urlPattern;
    private int blockedInt = 1;
    private File wordConfigFile;
    private File advertConfigFile;
    private File whitelistConfigFile;
    private File unicodeConfigFile;
    private FileConfiguration whitelistConfig;
    private FileConfiguration wordConfig;
    private FileConfiguration advertConfig;
    private FileConfiguration unicodeConfig;


    @Override
    public void onEnable() {
        regexWords = new HashMap<>();
        regexAdvert = new HashMap<>();
        unicodeBlacklist = new HashMap<>();
        unicodeWhitelist = new ArrayList<>();
        chatFilters = new ChatFilters(this);
        commandHandler = new CommandHandler(this);
        langManager = new LangManager(this);
        loadFilters = new LoadFilters(this);
        regexpGenerator = new RegexpGenerator(this);
        manager = new Manager(this);
        discordWebhookNotifier = new DiscordWebhookNotifier(this);
        try {
            langManager.loadLang();
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }

        scheduler = UniversalScheduler.getScheduler(this);
        instance = this;

        createCustomConfig();
        loadVariables();
        getCommand("chatfilter").setExecutor(new CommandMain(this));
        getCommand("clearchat").setExecutor(new ClearChatCommand(this));
        getCommand("chatfilter").setTabCompleter(new TabComplete());
        PluginManager pm = getServer().getPluginManager();
        SwearChatListener scl = new SwearChatListener(this);
        CapsChatListener ccl = new CapsChatListener(this);
        BooksListener bl = new BooksListener(this);
        SignListener sl = new SignListener(this);
        AnvilListener al = new AnvilListener(this);
        ChatDelayListener cdl = new ChatDelayListener(this);
        PauseChat pc = new PauseChat(this);
        CommandListener cl = new CommandListener(this);
        RepeatCharListener rcl = new RepeatCharListener(this);
        pm.registerEvent(AsyncPlayerChatEvent.class, scl, EventPriority.valueOf(getConfig().getString("EventPriority.SwearListener")), scl, this, true);
        pm.registerEvent(AsyncPlayerChatEvent.class, ccl, EventPriority.valueOf(getConfig().getString("EventPriority.CapsListener")), ccl, this, true);
        pm.registerEvent(PlayerEditBookEvent.class, bl, EventPriority.valueOf(getConfig().getString("EventPriority.BookListener")), bl, this, true);
        pm.registerEvent(SignChangeEvent.class, sl, EventPriority.valueOf(getConfig().getString("EventPriority.SignListener")), sl, this, true);
        pm.registerEvent(InventoryClickEvent.class, al, EventPriority.valueOf(getConfig().getString("EventPriority.AdvilListener")), al, this, true);
        pm.registerEvent(AsyncPlayerChatEvent.class, cdl, EventPriority.valueOf(getConfig().getString("EventPriority.ChatDelayListener")), cdl, this, true);
        pm.registerEvent(AsyncPlayerChatEvent.class, pc, EventPriority.valueOf(getConfig().getString("EventPriority.PauseChatListener")), pc, this, true);
        pm.registerEvent(PlayerCommandPreprocessEvent.class, cl, EventPriority.valueOf(getConfig().getString("EventPriority.CommandListener")), cl, this, true);
        pm.registerEvent(AsyncPlayerChatEvent.class, rcl, EventPriority.valueOf(getConfig().getString("EventPriority.RepeatCharListener")), rcl, this, true);
        saveDefaultConfig();
        getFilters().loadWordFilter();
        getFilters().loadAdvertFilter();
        getFilters().loadUnicodeFilter();
        getFilters().regexCompile();
        logMsg("[ChatFilter] Loaded using locale: " + getLang().locale);
        logMsg("[ChatFilter] " + regexWords.size() + " Enabled word filters.");
        logMsg("[ChatFilter] " + regexAdvert.size() + " Enabled advertising filters.");
        logMsg("[ChatFilter] " + (byPassWords.size() + byPassWords.size()) + " whitelisted items.");
        int pluginId = 13946;
        Metrics metrics = new Metrics(this, pluginId);
        metrics.addCustomChart(new Metrics.SimplePie("used_language", () -> {
            return getLang().locale.toString();
        }));
        metrics.addCustomChart(new Metrics.SimplePie("total_filters", () -> {
            return String.valueOf(regexWords.size() + regexAdvert.size());
        }));
        metrics.addCustomChart(new Metrics.SingleLineChart("block", () -> blockedInt));
    }

    @Override
    public void onDisable() {
        saveDefaultConfig();
    }

    public void loadVariables() {
        this.byPassWords = getWhitelistConfig().getStringList("bypassWords");
        this.byPassDNS = getWhitelistConfig().getStringList("bypassIP");
        this.CommandsOnFontEnabled = getConfig().getBoolean("CommandsOnFont.enabled");
        this.CommandsOnFontCommand = getConfig().getString("CommandsOnFont.command");
        this.CommandsOnSwearEnabled = getConfig().getBoolean("CommandsOnSwear.enabled");
        this.CommandsOnSwearCommand = getConfig().getString("CommandsOnSwear.command");
        this.CommandsOnAdvertisesEnabled = getConfig().getBoolean("CommandsOnAdvertises.enabled");
        this.CommandsOnAdvertisesCommand = getConfig().getString("CommandsOnAdvertises.command");
        this.CommandsOnSwearAndAdvertisesEnabled = getConfig().getBoolean("CommandsOnSwearAndAdvertises.enabled");
        this.CommandsOnSwearAndAdvertisesCommand = getConfig().getString("CommandsOnSwearAndAdvertises.command");
        this.settingsAllowURL = getConfig().getBoolean("settings.allowURL");
        this.settingsBlockFancyChat = getConfig().getBoolean("settings.blockFancyChat");
        this.settingsBlockCustomSybols = getConfig().getBoolean("settings.blockCustomSybols");
        this.settingsSwearHighLight = getConfig().getString("settings.swearHighLight");
        this.cmdCheck = getConfig().getBoolean("checkCommands");
        this.capsAmount = getConfig().getInt("settings.capsAmount");
        this.deCap = getConfig().getBoolean("settings.deCap");
        this.percentage = getConfig().getString("settings.similarMessagePercent");
        this.antiRepeatEnabled = getConfig().getBoolean("settings.antiRepeatEnabled");
        this.cancelChat = getConfig().getBoolean("settings.cancelChat");
        this.cancelChatReplace = getConfig().getString("settings.cancelChatReplace");
        this.URL_REGEX = getConfig().getString("URL_REGEX");
        this.enableLeetSpeak = getConfig().getBoolean("enableLeetSpeak");
        this.antiSpamEnabled = getConfig().getBoolean("antiSpam.enable");
        this.antiSpamReplaceAmount = getConfig().getInt("antiSpam.replaceAmount");

        this.repeatDelay = getConfig().getInt("settings.repeatDelay");
        this.defaultWordEnabled = getConfig().getBoolean("default.word.Enabled");
        this.defaultWordWarnStaff = getConfig().getBoolean("default.word.Warn.Staff");
        this.defaultWordWarnPlayer = getConfig().getBoolean("default.word.Warn.Player");
        this.defaultWordWarnConsole = getConfig().getBoolean("default.word.Warn.Console");
        this.defaultWordCancelChatCancel = getConfig().getBoolean("default.word.CancelChat.Cancel");
        this.defaultWordCancelReplace = getConfig().getBoolean("default.word.CancelChat.Replace");
        this.defaultWordCancelReplaceWith = getConfig().getString("default.word.CancelChat.ReplaceWith");
        this.defaultWordAction = getConfig().getStringList("default.word.Action");
        this.defaultIPEnabled = getConfig().getBoolean("default.ip.Enabled");
        this.defaultIPWarnStaff = getConfig().getBoolean("default.ip.Warn.Staff");
        this.defaultIPWarnPlayer = getConfig().getBoolean("default.ip.Warn.Player");
        this.defaultIPWarnConsole = getConfig().getBoolean("default.ip.Warn.Console");
        this.defaultIPCancelChatCancel = getConfig().getBoolean("default.ip.CancelChat.Cancel");
        this.defaultIPCancelReplace = getConfig().getBoolean("default.ip.CancelChat.Replace");
        this.defaultIPCancelReplaceWith = getConfig().getString("default.ip.CancelChat.ReplaceWith");
        this.defaultIPAction = getConfig().getStringList("default.ip.Action");
        this.antiSpamPattern = Pattern.compile("(\\S)\\1{" + getConfig().getInt("antiSpam.aboveAmount") + ",}");
        this.urlPattern = Pattern.compile(this.URL_REGEX);
        this.perWordOptionsEnable = getConfig().getBoolean("perWordOptions.enabled");
        this.perWordOptionsString = getConfig().getString("perWordOptions.nameOfList");
        this.discordWebhookEnabled = getConfig().getBoolean("discordWebhook.enabled");
        this.discordWebhookUrl = getConfig().getString("discordWebhook.url");
        this.discordWebhookUsername = getConfig().getString("discordWebhook.username");
        this.discordWebhookAvatarUrl = getConfig().getString("discordWebhook.avatarUrl");
        this.discordWebhookFooter = getConfig().getString("discordWebhook.embed.footer");
        this.discordWebhookColor = parseDiscordWebhookColor(getConfig().getString("discordWebhook.embed.color"));
        this.discordWebhookIncludeRegex = getConfig().getBoolean("discordWebhook.embed.includeRegex");
        this.discordWebhookIncludeCaughtTerms = getConfig().getBoolean("discordWebhook.embed.includeCaughtTerms");
        this.discordWebhookChatEnabled = getConfig().getBoolean("discordWebhook.contexts.chat");
        this.discordWebhookCommandEnabled = getConfig().getBoolean("discordWebhook.contexts.command");
        this.discordWebhookSignEnabled = getConfig().getBoolean("discordWebhook.contexts.sign");
        this.discordWebhookBookEnabled = getConfig().getBoolean("discordWebhook.contexts.book");
        this.discordWebhookAnvilEnabled = getConfig().getBoolean("discordWebhook.contexts.anvil");
    }

    public String colour(String s) {
        if (manager.supported("hex")) {
            String result = Manager.colorStringHex(s);
            return result;
        } else {
            String deserialized = LEGACY_SERIALIZER.serialize(LEGACY_SERIALIZER.deserialize(s));
            return deserialized;
        }
    }

    public void logMsg(String message) {
        consoleSender.sendMessage(message);
    }

    public LoadFilters getFilters() {
        return loadFilters;
    }

    public ChatFilters getChatFilters() {
        return chatFilters;
    }

    public LangManager getLang() {
        return langManager;
    }

    public FileConfiguration getWordConfig() {
        return this.wordConfig;
    }

    public FileConfiguration getAdvertConfig() {
        return this.advertConfig;
    }

    public FileConfiguration getWhitelistConfig() {
        return this.whitelistConfig;
    }

    public FileConfiguration getUnicodeConfig() {
        return this.unicodeConfig;
    }

    public RegexpGenerator regexpGenerator() {
        return this.regexpGenerator;
    }

    public void sendStaffMessage(String str) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.hasPermission("chatfilter.view")) {
                online.sendMessage(str);
            }
        }
    }

    public void sendConsole(Types type, String msg, Player p, String regexUsed, String pl) {
        if (!type.equals(Types.NOTYPE)) {
            blockedInt++;
            consoleSender.sendMessage("------- Match Type: " + type.id + " ~ " + pl.toUpperCase());
            consoleSender.sendMessage("Match: " + regexUsed);
            consoleSender.sendMessage("Catch > " + p.getName() + ": " + msg);
        }
    }

    public void sendDiscordWebhook(Types type, Player player, String source, String caughtText, String[] caughtTerms, String regexUsed) {
        discordWebhookNotifier.send(type, player, source, caughtText, caughtTerms, regexUsed);
    }

    public boolean isDiscordWebhookEnabledFor(String source) {
        if (!discordWebhookEnabled) {
            return false;
        }
        return switch (source.toLowerCase()) {
            case "chat" -> discordWebhookChatEnabled;
            case "command" -> discordWebhookCommandEnabled;
            case "sign" -> discordWebhookSignEnabled;
            case "book" -> discordWebhookBookEnabled;
            case "anvil" -> discordWebhookAnvilEnabled;
            default -> false;
        };
    }

    private int parseDiscordWebhookColor(String colorValue) {
        if (colorValue == null || colorValue.isBlank()) {
            return 16724530;
        }
        String normalized = colorValue.trim();
        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1);
        } else if (normalized.startsWith("0x") || normalized.startsWith("0X")) {
            normalized = normalized.substring(2);
        }
        try {
            if (normalized.matches("\\d+")) {
                return Integer.parseInt(normalized);
            }
            return Integer.parseInt(normalized, 16);
        } catch (NumberFormatException ignored) {
            return 16724530;
        }
    }

    private void createCustomConfig() {
        wordConfigFile = new File(getDataFolder(), "wordFilters.yml");
        advertConfigFile = new File(getDataFolder(), "advertFilters.yml");
        whitelistConfigFile = new File(getDataFolder(), "whitelisted.yml");
        unicodeConfigFile = new File(getDataFolder(), "unicodeFilters.yml");

        if (!whitelistConfigFile.exists()) {
            whitelistConfigFile.getParentFile().mkdirs();
            saveResource("whitelisted.yml", false);
        }
        if (!wordConfigFile.exists()) {
            wordConfigFile.getParentFile().mkdirs();
            saveResource("wordFilters.yml", false);
        }
        if (!advertConfigFile.exists()) {
            advertConfigFile.getParentFile().mkdirs();
            saveResource("advertFilters.yml", false);
        }
        if (!unicodeConfigFile.exists()) {
            unicodeConfigFile.getParentFile().mkdirs();
            saveResource("unicodeFilters.yml", false);
        }
        whitelistConfig = new YamlConfiguration();
        wordConfig = new YamlConfiguration();
        advertConfig = new YamlConfiguration();
        unicodeConfig = new YamlConfiguration();

        try {
            whitelistConfig.load(whitelistConfigFile);
            advertConfig.load(advertConfigFile);
            wordConfig.load(wordConfigFile);
            unicodeConfig.load(unicodeConfigFile);

        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
    }

    public void save() {
        try {
            whitelistConfig.save(whitelistConfigFile);
            advertConfig.save(advertConfigFile);
            wordConfig.save(wordConfigFile);
            unicodeConfig.save(unicodeConfigFile);
        } catch (IOException ignored) {
        }
    }

    public void reloadConfigs() throws Exception {
        whitelistConfig.load(whitelistConfigFile);
        advertConfig.load(advertConfigFile);
        wordConfig.load(wordConfigFile);
        unicodeConfig.load(unicodeConfigFile);
    }

    public static Object runTask(Runnable runnable) {
        if (scheduler != null) {
            return scheduler.runTask(runnable);
        } else {
            Bukkit.getScheduler().runTask(instance, runnable);
            return null;
        }
    }

    public static Object runTaskLater(Runnable runnable, long delay) {
        if (scheduler != null) {
            return scheduler.runTaskLater(runnable, delay);
        } else {
            Bukkit.getScheduler().runTaskLater(instance, runnable, delay);
            return null;
        }
    }

    /**
     * Entity-scoped variant. On Folia-family servers (CanvasMC) anything that touches a player's
     * state must run on that entity's scheduler, not the global one.
     */
    public static Object runTaskLater(org.bukkit.entity.Entity entity, Runnable runnable, long delay) {
        if (scheduler != null) {
            return scheduler.runTaskLater(entity, runnable, delay);
        } else {
            Bukkit.getScheduler().runTaskLater(instance, runnable, delay);
            return null;
        }
    }

    public static Object runTaskTimer(Runnable runnable, long delay, long period) {
        if (scheduler != null) {
            return scheduler.runTaskTimer(runnable, delay, period);
        } else {
            Bukkit.getScheduler().runTaskTimer(instance, runnable, delay, period);
            return null;
        }
    }

    public static TaskScheduler getScheduler() {
        return scheduler;
    }
}
