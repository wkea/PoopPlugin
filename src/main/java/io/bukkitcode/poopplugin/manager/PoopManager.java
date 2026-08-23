package io.bukkitcode.poopplugin.manager;

import io.bukkitcode.poopplugin.Poopplugin;
import io.bukkitcode.poopplugin.config.ConfigManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 掉💩逻辑管理：负责生成💩物品、掉落、冷却计时。
 */
public class PoopManager {

    private final Poopplugin plugin;
    private final ConfigManager config;

    // 玩家 UUID -> 冷却结束的时间戳（毫秒）
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public PoopManager(Poopplugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfigManager();
    }

    /**
     * 玩家是否处于冷却中。
     */
    public boolean isOnCooldown(Player player) {
        Long end = cooldowns.get(player.getUniqueId());
        if (end == null) {
            return false;
        }
        if (System.currentTimeMillis() >= end) {
            cooldowns.remove(player.getUniqueId());
            return false;
        }
        return true;
    }

    /**
     * 让玩家拉💩：生成物品并掉落在脚下。
     */
    public void poop(Player player) {
        Location loc = player.getLocation();

        // 生成💩物品
        ItemStack poop = createPoopItem();
        // 掉落在玩家脚下（略高于地面，避免卡进方块）
        loc.getWorld().dropItemNaturally(loc, poop);

        // 播放音效
        if (config.isSoundEnabled()) {
            player.getWorld().playSound(loc, Sound.ENTITY_VILLAGER_AMBIENT, 1.0f, 0.5f);
        }

        // 发送提示
        if (config.isMessageEnabled()) {
            String msg = config.getMessagePoop().replace("{player}", player.getName());
            player.sendMessage(msg);
        }

        // 记录冷却
        cooldowns.put(player.getUniqueId(),
                System.currentTimeMillis() + config.getCooldown() * 1000L);
    }

    /**
     * 构建💩物品。
     */
    private ItemStack createPoopItem() {
        Material material = Material.matchMaterial(config.getPoopMaterial());
        if (material == null) {
            material = Material.BROWN_DYE;
        }

        ItemStack item = new ItemStack(material, config.getPoopAmount());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(config.getPoopDisplayName());
            meta.setLore(config.getPoopLore());
            item.setItemMeta(meta);
        }
        return item;
    }
}
