package top.touchstudio.tabprefix;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class TabPrefixPlugin extends JavaPlugin implements Listener {

    private static TabPrefixPlugin instance;
    private PrefixManager prefixManager;
    private TitleAnvilGUI anvilGUI;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        
        prefixManager = new PrefixManager(this);
        anvilGUI = new TitleAnvilGUI(this);
        
        getCommand("tabprefix").setExecutor(new TabPrefixCommand(this));
        getCommand("tabprefix").setTabCompleter(new TabPrefixCommand(this));
        getCommand("title").setExecutor(new TitleCommand(this));
        
        Bukkit.getPluginManager().registerEvents(this, this);
        
        // 为所有在线玩家更新前缀
        for (Player player : Bukkit.getOnlinePlayers()) {
            prefixManager.updatePlayerPrefix(player);
        }
        
        getLogger().info("TabPrefix 已启用！");
    }

    @Override
    public void onDisable() {
        getLogger().info("TabPrefix 已禁用！");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // 延迟1tick确保玩家完全加入
        Bukkit.getScheduler().runTaskLater(this, () -> {
            prefixManager.updatePlayerPrefix(event.getPlayer());
        }, 1L);
    }

    public static TabPrefixPlugin getInstance() {
        return instance;
    }

    public PrefixManager getPrefixManager() {
        return prefixManager;
    }

    public TitleAnvilGUI getAnvilGUI() {
        return anvilGUI;
    }
}
