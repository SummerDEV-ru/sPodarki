package su.saminolov;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GiftCommand implements CommandExecutor, TabCompleter {

    private final PodarokPlugin plugin;

    public GiftCommand(PodarokPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {

            case "set" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cТолько для игроков!"); return true;
                }
                if (!sender.hasPermission("podarok.admin")) {
                    sender.sendMessage("§cНет прав!"); return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cИспользование: /podarok set <1-15>"); return true;
                }
                try {
                    int id = Integer.parseInt(args[1]);
                    if (id < 1 || id > 15) {
                        sender.sendMessage("§cID подарка должен быть от 1 до 15!"); return true;
                    }
                    plugin.getGiftManager().setGiftLocation(id, player.getLocation());
                    sender.sendMessage("§aПозиция §6★ Подарка #" + id + " §6★ §aустановлена!");
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cНеверный номер подарка!");
                }
            }

            case "tp" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§cТолько для игроков!"); return true;
                }
                if (!sender.hasPermission("podarok.admin")) {
                    sender.sendMessage("§cНет прав!"); return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cИспользование: /podarok tp <1-15>"); return true;
                }
                try {
                    int id = Integer.parseInt(args[1]);
                    Gift gift = plugin.getGiftManager().getGifts().get(id);
                    if (gift == null) {
                        sender.sendMessage("§cПодарок #" + id + " не найден!"); return true;
                    }
                    player.teleport(gift.getBaseLocation());
                    sender.sendMessage("§aТелепорт к §6★ Подарку #" + id + " §6★");
                } catch (NumberFormatException e) {
                    sender.sendMessage("§cНеверный номер подарка!");
                }
            }

            case "list" -> {
                if (!sender.hasPermission("podarok.admin")) {
                    sender.sendMessage("§cНет прав!"); return true;
                }
                sender.sendMessage("§6═══ Список подарков ═══");
                for (int i = 1; i <= 15; i++) {
                    String path = "gifts." + i;
                    if (plugin.getConfig().contains(path + ".world")) {
                        String w = plugin.getConfig().getString(path + ".world");
                        double x = plugin.getConfig().getDouble(path + ".x");
                        double y = plugin.getConfig().getDouble(path + ".y");
                        double z = plugin.getConfig().getDouble(path + ".z");
                        boolean spawned = plugin.getGiftManager().getGifts().containsKey(i);
                        String status = spawned ? "§a✓" : "§c✗";
                        sender.sendMessage(String.format("%s §e#%d §7[%s] §f%.1f, %.1f, %.1f",
                            status, i, w, x, y, z));
                    } else {
                        sender.sendMessage("§c✗ §e#" + i + " §7— не установлен");
                    }
                }
            }

            case "reload" -> {
                if (!sender.hasPermission("podarok.admin")) {
                    sender.sendMessage("§cНет прав!"); return true;
                }
                plugin.reloadConfig();
                plugin.getGiftManager().spawnAllGifts();
                sender.sendMessage("§aКонфиг перезагружен, подарки переспавнены!");
            }

            case "progress" -> {
                Player target;
                if (args.length >= 2 && sender.hasPermission("podarok.admin")) {
                    target = Bukkit.getPlayer(args[1]);
                    if (target == null) {
                        sender.sendMessage("§cИгрок §f" + args[1] + " §cне найден!");
                        return true;
                    }
                } else if (sender instanceof Player p) {
                    target = p;
                } else {
                    sender.sendMessage("§cУкажите ник: /podarok progress <ник>"); return true;
                }

                int required = plugin.getConfig().getInt("clicks-required", 15);
                PlayerDataManager pdm = plugin.getPlayerDataManager();
                int total = pdm.getCollectedCount(target.getUniqueId());

                sender.sendMessage("§6═══ Прогресс §e" + target.getName() + " §6═══");
                for (int i = 1; i <= 15; i++) {
                    int c = pdm.getClicks(target.getUniqueId(), i);
                    if (c >= required) {
                        sender.sendMessage("§a✓ §eПодарок #" + i + " §7(собран)");
                    } else {
                        sender.sendMessage("§7✗ §eПодарок #" + i + " §7— §f" + c + "§7/§f" + required + " кликов");
                    }
                }
                sender.sendMessage("§7Итого: §e" + total + "§7/§e15");
            }

            case "reset" -> {
                if (!sender.hasPermission("podarok.admin")) {
                    sender.sendMessage("§cНет прав!"); return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cИспользование: /podarok reset <ник> [id]"); return true;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage("§cИгрок §f" + args[1] + " §cне найден (должен быть онлайн)!"); return true;
                }
                if (args.length >= 3) {
                    try {
                        int id = Integer.parseInt(args[2]);
                        plugin.getPlayerDataManager().resetGift(target.getUniqueId(), id);
                        sender.sendMessage("§aСброшен подарок #" + id + " для §f" + target.getName());
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§cНеверный ID подарка!");
                    }
                } else {
                    plugin.getPlayerDataManager().resetPlayer(target.getUniqueId());
                    sender.sendMessage("§aВесь прогресс §f" + target.getName() + " §aсброшен!");
                }
            }

            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6═══ sPodarok — Помощь ═══");
        if (sender.hasPermission("podarok.admin")) {
            sender.sendMessage("§e/podarok set <1-15> §7— поставить подарок на вашу позицию");
            sender.sendMessage("§e/podarok tp <1-15> §7— телепортироваться к подарку");
            sender.sendMessage("§e/podarok list §7— список всех подарков");
            sender.sendMessage("§e/podarok reload §7— перезагрузить конфиг");
            sender.sendMessage("§e/podarok reset <ник> [id] §7— сбросить прогресс");
        }
        sender.sendMessage("§e/podarok progress §7— ваш прогресс сбора");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("progress"));
            if (sender.hasPermission("podarok.admin")) {
                subs.addAll(Arrays.asList("set", "tp", "list", "reload", "reset"));
            }
            return filter(subs, args[0]);
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("set") || args[0].equalsIgnoreCase("tp")) {
                return filter(Arrays.asList("1","2","3","4","5","6","7","8","9","10","11","12","13","14","15"), args[1]);
            }
            if (args[0].equalsIgnoreCase("reset") || args[0].equalsIgnoreCase("progress")) {
                List<String> names = new ArrayList<>();
                for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
                return filter(names, args[1]);
            }
        }
        return List.of();
    }

    private List<String> filter(List<String> list, String prefix) {
        List<String> result = new ArrayList<>();
        for (String s : list) {
            if (s.toLowerCase().startsWith(prefix.toLowerCase())) result.add(s);
        }
        return result;
    }
}
