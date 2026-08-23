# 💩 PoopPlugin 拉💩插件

一个趣味十足的 Bukkit 插件：**玩家蹲下超过设定时长后，会自动掉落一坨💩（棕色染料）**。

## 功能特性

- 🧻 蹲下计时：蹲下满 `sneak-time` 秒后自动掉💩
- ⏱️ 冷却机制：拉完一次后需等待冷却才能再次拉
- 🔊 音效 + 提示消息（可开关）
- 🎨 掉落物可自定义显示名称、lore、数量
- ⚙️ 全部参数可在 `config.yml` 中配置

## 使用方式

玩家蹲下（默认 10 秒）后，脚下会自动掉落一坨💩。蹲下期间站起会取消计时，冷却未结束时会收到提示。

## 配置文件（config.yml）

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `version` | 配置版本号（用于检测旧配置） | 1 |
| `sneak-time` | 蹲下多少秒触发掉💩 | 10 |
| `cooldown` | 拉完一次后的冷却秒数 | 30 |
| `poop.material` | 掉落物品类型 | BROWN_DYE |
| `poop.amount` | 每次掉落数量 | 1 |
| `poop.display-name` | 掉落物显示名称 | &6💩 |
| `poop.lore` | 掉落物 lore 描述 | 新鲜出炉的… |
| `behavior.sound` | 是否播放音效 | true |
| `behavior.message` | 是否发送提示消息 | true |
| `messages.*` | 各类提示消息文本 | - |

> 提示：若检测到旧版本配置（`version` 不匹配），插件会在控制台输出警告，建议删除 `config.yml` 后重启以生成新配置。

## 兼容性

- 兼容版本：1.16.x / 1.18.x / 1.20.x
- 基于标准 Bukkit / Spigot API，无第三方硬依赖

## 构建

标准 Maven / Gradle 项目，主类为 `io.bukkitcode.poopplugin.Poopplugin`。
