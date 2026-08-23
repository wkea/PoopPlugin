package io.bukkitcode.poopplugin;

import io.bukkitcode.poopplugin.config.ConfigManager;
import io.bukkitcode.poopplugin.listener.EatListener;
import io.bukkitcode.poopplugin.listener.SneakListener;
import io.bukkitcode.poopplugin.manager.PoopManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 拉💩插件主类：蹲下超过设定时长后自动掉落💩。
 */
public final class Poopplugin extends JavaPlugin {

    private ConfigManager configManager;
    private PoopManager poopManager;

    @Override
    public void onEnable() {
        // 1. 加载配置
        configManager = new ConfigManager(this);
        configManager.load();

        // 2. 初始化掉💩管理器
        poopManager = new PoopManager(this);

        // 3. 注册监听器
        getServer().getPluginManager().registerEvents(new SneakListener(this), this);
        getServer().getPluginManager().registerEvents(new EatListener(this), this);

        getLogger().info("拉💩插件已启用！蹲下 " + configManager.getSneakTime()
                + " 秒即可拉出💩。");
    }

    @Override
    public void onDisable() {
        getLogger().info("拉💩插件已卸载，玩家们终于可以安心蹲下了。");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PoopManager getPoopManager() {
        return poopManager;
    }
}
