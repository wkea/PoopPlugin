package io.bukkitcode.poopplugin.config;

import io.bukkitcode.poopplugin.Poopplugin;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * 配置管理类：负责加载、读取配置，并检测旧版本配置。
 */
public class ConfigManager {

    private final Poopplugin plugin;
    private FileConfiguration config;

    // 当前配置版本，与 config.yml 中的 version 对应
    private static final int CONFIG_VERSION = 1;

    public ConfigManager(Poopplugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 加载配置。若配置版本过旧，会提示 OP。
     */
    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        int fileVersion = config.getInt("version", 0);
        if (fileVersion != CONFIG_VERSION) {
            plugin.getLogger().warning("检测到旧版本配置文件 (version=" + fileVersion
                    + ")，当前需要 version=" + CONFIG_VERSION + "。");
            plugin.getLogger().warning("建议删除 config.yml 后重启服务器以生成新配置，"
                    + "或手动对照新配置补全缺失项。");
        }
    }

    public FileConfiguration getConfig() {
        return config;
    }

    /** 蹲下多少秒触发掉💩 */
    public int getSneakTime() {
        return Math.max(1, config.getInt("sneak-time", 10));
    }

    /** 冷却秒数 */
    public int getCooldown() {
        return Math.max(0, config.getInt("cooldown", 30));
    }

    /** 掉落的物品类型 */
    public String getPoopMaterial() {
        return config.getString("poop.material", "BROWN_DYE");
    }

    /** 每次掉落数量 */
    public int getPoopAmount() {
        return Math.max(1, config.getInt("poop.amount", 1));
    }

    /** 掉落物显示名称 */
    public String getPoopDisplayName() {
        return color(config.getString("poop.display-name", "&6💩"));
    }

    /** 掉落物 lore */
    public java.util.List<String> getPoopLore() {
        java.util.List<String> lore = config.getStringList("poop.lore");
        lore.replaceAll(this::color);
        return lore;
    }

    /** 是否播放音效 */
    public boolean isSoundEnabled() {
        return config.getBoolean("behavior.sound", true);
    }

    /** 是否发送提示消息 */
    public boolean isMessageEnabled() {
        return config.getBoolean("behavior.message", true);
    }

    /** 蹲下开始提示 */
    public String getMessageStart() {
        return color(config.getString("messages.start", "&7你开始酝酿了…"));
    }

    /** 掉💩提示 */
    public String getMessagePoop() {
        return color(config.getString("messages.poop", "&6{player} &7拉出了一坨💩！"));
    }

    /** 冷却提示 */
    public String getMessageCooldown() {
        return color(config.getString("messages.cooldown", "&c你还没缓过来，再等等吧！"));
    }

    /** 颜色代码转换 */
    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
