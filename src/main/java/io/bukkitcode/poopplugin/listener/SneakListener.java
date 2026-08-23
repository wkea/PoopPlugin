package io.bukkitcode.poopplugin.listener;

import io.bukkitcode.poopplugin.Poopplugin;
import io.bukkitcode.poopplugin.config.ConfigManager;
import io.bukkitcode.poopplugin.manager.PoopManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 蹲下计时监听器：玩家蹲下开始计时，蹲满时长后触发掉💩。
 */
public class SneakListener implements Listener {

    private final Poopplugin plugin;
    private final ConfigManager config;
    private final PoopManager poopManager;

    // 玩家 UUID -> 蹲下计时任务
    private final Map<UUID, BukkitRunnable> tasks = new HashMap<>();

    public SneakListener(Poopplugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfigManager();
        this.poopManager = plugin.getPoopManager();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();

        if (event.isSneaking()) {
            // 开始蹲下：启动计时任务
            startTiming(player);
        } else {
            // 站起：取消计时
            cancelTiming(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // 玩家退出时清理计时任务
        cancelTiming(event.getPlayer());
    }

    /**
     * 开始蹲下计时。
     */
    private void startTiming(Player player) {
        // 若已在计时，忽略
        if (tasks.containsKey(player.getUniqueId())) {
            return;
        }

        // 冷却检查
        if (poopManager.isOnCooldown(player)) {
            if (config.isMessageEnabled()) {
                player.sendMessage(config.getMessageCooldown());
            }
            return;
        }

        if (config.isMessageEnabled()) {
            player.sendMessage(config.getMessageStart());
        }

        int sneakTime = config.getSneakTime();
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                // 计时结束：掉💩并清理任务
                poopManager.poop(player);
                tasks.remove(player.getUniqueId());
            }
        };
        tasks.put(player.getUniqueId(), task);
        task.runTaskLater(plugin, sneakTime * 20L);
    }

    /**
     * 取消蹲下计时。
     */
    private void cancelTiming(Player player) {
        BukkitRunnable task = tasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }
}
