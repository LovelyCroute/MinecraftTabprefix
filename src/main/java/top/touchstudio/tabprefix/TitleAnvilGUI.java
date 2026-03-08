package top.touchstudio.tabprefix;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.view.AnvilView;
import top.touchstudio.money.api.MoneyAPI;

import java.util.*;

public class TitleAnvilGUI implements Listener {

    private final TabPrefixPlugin plugin;
    private final Map<AnvilView, UUID> activeAnvils = new HashMap<>();
    private final Set<UUID> noPickupPlayers = new HashSet<>();

    public TitleAnvilGUI(TabPrefixPlugin plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void open(Player player) {
        int cost = plugin.getConfig().getInt("title-cost", 2000);
        
        // 使用 MenuType.ANVIL.create() 创建铁砧
        AnvilView view = MenuType.ANVIL.create(player, "修改头衔 (花费: ¥" + cost + ")");
        
        // 创建命名牌放在左边槽位
        ItemStack nameTag = new ItemStack(Material.NAME_TAG);
        ItemMeta meta = nameTag.getItemMeta();
        
        // 如果玩家已有头衔，显示当前头衔
        String currentPrefix = plugin.getPrefixManager().getPrefix(player);
        if (currentPrefix.isEmpty()) {
            meta.displayName(Component.text("输入头衔"));
        } else {
            meta.displayName(Component.text(currentPrefix.replace('&', '§').trim()));
        }
        
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("§7在上方输入你想要的头衔"));
        lore.add(Component.text("§7支持颜色代码: &c红 &a绿 &b蓝"));
        lore.add(Component.text(""));
        lore.add(Component.text("§e修改费用: §6¥" + cost + " 硬币"));
        lore.add(Component.text(""));
        lore.add(Component.text("§a点击结果槽位确认修改"));
        meta.lore(lore);
        nameTag.setItemMeta(meta);
        
        view.setMaximumRepairCost(0);
        view.setItem(0, nameTag); // 放在左边槽位
        activeAnvils.put(view, player.getUniqueId());
        player.openInventory(view);
        
        player.sendMessage("§e请在铁砧中输入你想要的头衔，然后点击结果确认");
        player.sendMessage("§7修改头衔需要花费 §6¥" + cost + " 硬币");
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!(event.getView() instanceof AnvilView anvilView)) return;
        if (!activeAnvils.containsKey(anvilView)) return;

        // 阻止所有类型的点击操作
        event.setCancelled(true);
        
        // 阻止 Shift 点击
        if (event.isShiftClick()) {
            event.setCancelled(true);
            return;
        }
        
        // 阻止数字键点击
        if (event.getHotbarButton() >= 0) {
            event.setCancelled(true);
            return;
        }
        
        // 阻止拖拽
        if (event.getClick().isCreativeAction()) {
            event.setCancelled(true);
            return;
        }

        // 只处理结果槽位点击（槽位2）
        if (event.getRawSlot() != 2) return;
        
        ItemStack result = event.getCurrentItem();
        if (result == null || result.getType() == Material.AIR) {
            player.sendMessage("§c请先在输入框输入头衔！");
            return;
        }

        // 从 AnvilView 获取输入的文字
        String newTitle = anvilView.getRenameText();
        
        if (newTitle == null || newTitle.isEmpty()) {
            player.sendMessage("§c请先输入头衔！");
            return;
        }

        int cost = plugin.getConfig().getInt("title-cost", 2000);
        
        // 管理员免费
        boolean isAdmin = player.hasPermission("tabprefix.admin");

        if (!isAdmin) {
            // 检查 MoneyPlugin 是否可用
            MoneyAPI api = MoneyAPI.getInstance();
            if (!api.isEnabled()) {
                player.sendMessage("§c经济系统不可用！");
                player.closeInventory();
                return;
            }

            // 检查余额
            if (!api.hasEnough(player, cost)) {
                player.sendMessage("§c你的硬币不足！需要 §6¥" + cost + " §c硬币");
                player.closeInventory();
                return;
            }
        }

        // 设置头衔
        plugin.getPrefixManager().setPrefix(player, newTitle + " ");
        
        // 头衔设置成功后扣费
        if (!isAdmin) {
            MoneyAPI api = MoneyAPI.getInstance();
            if (!api.takeMoney(player, cost)) {
                // 扣费失败，回滚头衔设置
                player.sendMessage("§c扣费失败！头衔修改已取消");
                player.closeInventory();
                return;
            }
        }
        
        // 添加到禁止捡起物品列表
        noPickupPlayers.add(player.getUniqueId());
        
        // 先清除铁砧中的物品，再关闭界面
        anvilView.setItem(0, null);
        anvilView.setItem(1, null);
        anvilView.setItem(2, null);
        
        // 2秒后移除限制
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            noPickupPlayers.remove(player.getUniqueId());
        }, 40L); // 40 ticks = 2秒
        
        activeAnvils.remove(anvilView);
        player.closeInventory();
        player.sendMessage("§a头衔修改成功！");
        player.sendMessage("§7新头衔: " + newTitle.replace('&', '§'));
        if (!isAdmin) {
            player.sendMessage("§7已扣除 §6¥" + cost + " §7硬币");
        } else {
            player.sendMessage("§7(管理员免费)");
        }
    }

    @EventHandler
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        
        // 如果玩家在禁止捡起物品列表中，取消捡起
        if (noPickupPlayers.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        if (!(event.getView() instanceof AnvilView anvilView)) return;
        if (!activeAnvils.containsKey(anvilView)) return;
        
        // 阻止所有拖拽操作
        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getView() instanceof AnvilView anvilView)) return;
        if (!activeAnvils.containsKey(anvilView)) {
            return;
        }
        
        // 立即清除物品，防止返还给玩家
        anvilView.setItem(0, null);
        anvilView.setItem(1, null);
        anvilView.setItem(2, null);
        
        activeAnvils.remove(anvilView);
    }
}
