/*
 * @Author: error: error: git config user.name & please set dead value or install git && error: git config user.email & please set dead value or install git & please set dead value or install git
 * @Date: 2026-01-03 17:48:51
 * @LastEditors: error: error: git config user.name & please set dead value or install git && error: git config user.email & please set dead value or install git & please set dead value or install git
 * @LastEditTime: 2026-01-03 17:49:40
 * @FilePath: \MoreShopItemd:\Blocklife\TabPrefix\src\main\java\top\touchstudio\tabprefix\PrefixManager.java
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
package top.touchstudio.tabprefix;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class PrefixManager {

    private final TabPrefixPlugin plugin;

    public PrefixManager(TabPrefixPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 获取玩家的前缀
     * 优先级: 个人前缀 > 权限组前缀 > 默认前缀
     */
    public String getPrefix(Player player) {
        // 1. 检查个人前缀
        String personalPrefix = plugin.getConfig().getString("players." + player.getName());
        if (personalPrefix != null && !personalPrefix.isEmpty()) {
            return personalPrefix;
        }

        // 2. 检查权限组前缀
        ConfigurationSection groups = plugin.getConfig().getConfigurationSection("groups");
        if (groups != null) {
            for (String groupName : groups.getKeys(false)) {
                String permission = groups.getString(groupName + ".permission");
                if (permission != null && player.hasPermission(permission)) {
                    String groupPrefix = groups.getString(groupName + ".prefix");
                    if (groupPrefix != null) {
                        return groupPrefix;
                    }
                }
            }
        }

        // 3. 返回默认前缀
        return plugin.getConfig().getString("default-prefix", "");
    }

    /**
     * 设置玩家个人前缀
     */
    public void setPrefix(Player player, String prefix) {
        plugin.getConfig().set("players." + player.getName(), prefix);
        plugin.saveConfig();
        updatePlayerPrefix(player);
    }

    /**
     * 移除玩家个人前缀
     */
    public void removePrefix(Player player) {
        plugin.getConfig().set("players." + player.getName(), null);
        plugin.saveConfig();
        updatePlayerPrefix(player);
    }

    /**
     * 更新玩家的Tab列表显示名
     */
    public void updatePlayerPrefix(Player player) {
        String prefix = getPrefix(player);
        
        // 如果头衔没有颜色代码，添加默认绿色
        String coloredPrefix = prefix;
        if (!prefix.isEmpty() && !prefix.contains("&")) {
            coloredPrefix = "&a" + prefix; // 添加绿色代码
        }
        
        String displayName = translateColor(coloredPrefix) + player.getName();
        
        Component component = LegacyComponentSerializer.legacyAmpersand().deserialize(displayName);
        player.playerListName(component);
        
        // 使用 Team 系统实现按头衔字数排序
        updatePlayerTeam(player, prefix);
    }
    
    /**
     * 更新玩家的 Team 以实现排序
     * 头衔短的在前面，长的在后面，没头衔的在最后
     * 通过精细的排序值实现表格式布局
     */
    private void updatePlayerTeam(Player player, String prefix) {
        var scoreboard = plugin.getServer().getScoreboardManager().getMainScoreboard();
        
        // 移除玩家的旧 Team
        var oldTeam = scoreboard.getPlayerTeam(player);
        if (oldTeam != null) {
            oldTeam.removePlayer(player);
        }
        
        // 计算前缀的实际显示字数（去除颜色代码）
        String cleanPrefix = prefix.replaceAll("&[0-9a-fk-or]", "").trim();
        int prefixLength = cleanPrefix.length();
        
        // 按字数分组，创造表格效果
        // 0字（无头衔）: 80-99 (排最后，留出空间)
        // 1-10字: 01-10 (有头衔的玩家)
        // 11+字: 11-20 (长头衔)
        String teamName;
        if (prefixLength == 0) {
            teamName = "prefix_80"; // 无头衔排最后，前面留出大量空间
        } else if (prefixLength <= 10) {
            teamName = String.format("prefix_%02d", prefixLength);
        } else {
            teamName = String.format("prefix_%02d", Math.min(20, 10 + (prefixLength - 10)));
        }
        
        var team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
        }
        
        team.addPlayer(player);
    }

    /**
     * 转换颜色代码 & -> §
     */
    private String translateColor(String text) {
        if (text == null) return "";
        return text.replace('&', '§');
    }

    /**
     * 重载配置并更新所有玩家
     */
    public void reload() {
        plugin.reloadConfig();
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            updatePlayerPrefix(player);
        }
    }
}
