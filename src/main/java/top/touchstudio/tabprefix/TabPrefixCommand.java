package top.touchstudio.tabprefix;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TabPrefixCommand implements CommandExecutor, TabCompleter {

    private final TabPrefixPlugin plugin;

    public TabPrefixCommand(TabPrefixPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, 
                            @NotNull String label, @NotNull String[] args) {
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "set" -> handleSet(sender, args);
            case "remove" -> handleRemove(sender, args);
            case "reload" -> handleReload(sender);
            case "info" -> handleInfo(sender, args);
            default -> sendHelp(sender);
        }

        return true;
    }

    private void handleSet(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tabprefix.admin")) {
            sender.sendMessage("§c你没有权限执行此命令！");
            return;
        }

        if (args.length < 3) {
            sender.sendMessage("§e用法: /tabprefix set <玩家> <前缀>");
            sender.sendMessage("§7示例: /tabprefix set Steve &c[VIP] ");
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§c玩家 " + args[1] + " 不在线！");
            return;
        }

        // 合并剩余参数作为前缀
        String prefix = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        
        plugin.getPrefixManager().setPrefix(target, prefix);
        sender.sendMessage("§a已将 " + target.getName() + " 的前缀设置为: " + prefix.replace('&', '§'));
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tabprefix.admin")) {
            sender.sendMessage("§c你没有权限执行此命令！");
            return;
        }

        if (args.length < 2) {
            sender.sendMessage("§e用法: /tabprefix remove <玩家>");
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§c玩家 " + args[1] + " 不在线！");
            return;
        }

        plugin.getPrefixManager().removePrefix(target);
        sender.sendMessage("§a已移除 " + target.getName() + " 的个人前缀");
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("tabprefix.admin")) {
            sender.sendMessage("§c你没有权限执行此命令！");
            return;
        }

        plugin.getPrefixManager().reload();
        sender.sendMessage("§a配置已重载！");
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("tabprefix.admin")) {
            sender.sendMessage("§c你没有权限执行此命令！");
            return;
        }
        
        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§c玩家 " + args[1] + " 不在线！");
                return;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            sender.sendMessage("§c请指定玩家名！");
            return;
        }

        String prefix = plugin.getPrefixManager().getPrefix(target);
        sender.sendMessage("§e" + target.getName() + " 的当前前缀: " + 
                          (prefix.isEmpty() ? "§7(无)" : prefix.replace('&', '§')));
    }

    private void sendHelp(CommandSender sender) {
        if (!sender.hasPermission("tabprefix.admin")) {
            sender.sendMessage("§c你没有权限使用此命令！");
            sender.sendMessage("§7普通玩家请使用 §e/title §7修改头衔");
            return;
        }
        sender.sendMessage("§6§l===== TabPrefix 帮助 =====");
        sender.sendMessage("§e/tabprefix set <玩家> <前缀> §7- 设置玩家前缀");
        sender.sendMessage("§e/tabprefix remove <玩家> §7- 移除玩家前缀");
        sender.sendMessage("§e/tabprefix info [玩家] §7- 查看前缀信息");
        sender.sendMessage("§e/tabprefix reload §7- 重载配置");
        sender.sendMessage("§7前缀支持颜色代码，如 &c红色 &a绿色");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                 @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        // 非管理员不显示任何补全
        if (!sender.hasPermission("tabprefix.admin")) {
            return completions;
        }

        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("set", "remove", "info", "reload");
            for (String sub : subCommands) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    completions.add(sub);
                }
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("set") || sub.equals("remove") || sub.equals("info")) {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                        completions.add(player.getName());
                    }
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            completions.addAll(Arrays.asList("&c[VIP]", "&6[MVP]", "&4[管理]", "&a[会员]"));
        }

        return completions;
    }
}
