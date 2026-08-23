package io.bukkitcode.poopplugin.manager;

import io.bukkitcode.poopplugin.Poopplugin;
import io.bukkitcode.poopplugin.config.ConfigManager;
import org.bukkit.NamespacedKey;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 掉💩逻辑管理：负责生成💩物品、掉落、冷却计时。
 */
public class PoopManager {

    private final Poopplugin plugin;
    private final ConfigManager config;

    // 用于识别"这是我们掉的💩"的自定义 NBT 键
    private final NamespacedKey poopKey;

    // 玩家 UUID -> 冷却结束的时间戳（毫秒）
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public PoopManager(Poopplugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfigManager();
        this.poopKey = new NamespacedKey(plugin, "poop");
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
            material = Material.COOKED_BEEF;
        }

        ItemStack item = new ItemStack(material, config.getPoopAmount());
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(config.getPoopDisplayName());
            meta.setLore(config.getPoopLore());

            // 打上自定义 NBT 标记，用于识别"这是我们掉的💩"
            meta.getPersistentDataContainer().set(poopKey, PersistentDataType.BYTE, (byte) 1);

            // 附魔特效（发光）：加一个隐藏的耐久附魔，并隐藏附魔信息
            if (config.isEnchantGlow()) {
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            }

            item.setItemMeta(meta);
        }
        return item;
    }

    /**
     * 判断物品是否是我们掉落的💩。
     */
    public boolean isPoop(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta().getPersistentDataContainer()
                .has(poopKey, PersistentDataType.BYTE);
    }

    /**
     * 玩家吃掉💩后触发效果。
     */
    public void applyEffects(Player player) {
        int duration = config.getEffectDuration() * 20; // 秒 -> tick

        if (config.isNauseaEnabled()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, duration, 0));
        }
        if (config.isStrengthEnabled()) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.INCREASE_DAMAGE, duration, config.getStrengthAmplifier()));
        }
        if (config.isResistanceEnabled()) {
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.DAMAGE_RESISTANCE, duration, config.getResistanceAmplifier()));
        }

        if (config.isMessageEnabled()) {
            player.sendMessage(config.getMessageEat());
        }
    }
}
