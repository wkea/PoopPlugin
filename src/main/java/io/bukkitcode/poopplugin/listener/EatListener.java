package io.bukkitcode.poopplugin.listener;

import io.bukkitcode.poopplugin.Poopplugin;
import io.bukkitcode.poopplugin.manager.PoopManager;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;

/**
 * 吃掉💩监听器：玩家吃掉我们掉落的熟牛肉💩时触发效果。
 */
public class EatListener implements Listener {

    private final Poopplugin plugin;
    private final PoopManager poopManager;

    public EatListener(Poopplugin plugin) {
        this.plugin = plugin;
        this.poopManager = plugin.getPoopManager();
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        // 只处理熟牛肉
        if (event.getItem().getType() != Material.COOKED_BEEF) {
            return;
        }

        // 判断是不是我们掉的💩
        if (!poopManager.isPoop(event.getItem())) {
            return;
        }

        // 触发效果
        poopManager.applyEffects(event.getPlayer());
    }
}
