package su.saminolov;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

public class GiftListener implements Listener {

    private final PodarokPlugin plugin;

    public GiftListener(PodarokPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ArmorStand)) return;

        Gift gift = plugin.getGiftManager().getGiftByEntity(event.getRightClicked());
        if (gift == null) return;

        event.setCancelled(true);

        Player player = event.getPlayer();
        PlayerDataManager pdm = plugin.getPlayerDataManager();
        int required = plugin.getConfig().getInt("clicks-required", 15);

        if (pdm.hasCollected(player.getUniqueId(), gift.getId())) {
            player.sendMessage("§eВы уже собрали §6★ Подарок #" + gift.getId() + " §6★§e!");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 0.8f);
            return;
        }

        int clicks = pdm.addClick(player.getUniqueId(), gift.getId());

        if (clicks < 0 || clicks >= required) {
            onGiftCollected(player, gift);
            return;
        }

        int remaining = required - clicks;
        player.sendMessage("§6★ §eПодарок #" + gift.getId() + " §6★ §7— осталось §f" + remaining + " §7кликов");

        float pitch = 0.5f + (clicks * 0.05f);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, Math.min(pitch, 2.0f));
    }

    private void onGiftCollected(Player player, Gift gift) {
        int reward = plugin.getConfig().getInt("riliks-reward", 500);

        String giveCmd = plugin.getConfig()
            .getString("riliks-command", "p give %player% %amount%")
            .replace("%player%", player.getName())
            .replace("%amount%", String.valueOf(reward));
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), giveCmd);

        player.sendMessage("");
        player.sendMessage("§6★★ §eВы открыли §6★ Подарок #" + gift.getId() + " §6★§e! §6★★");
        player.sendMessage("§7Награда: §a+" + reward + " §7риликов!");
        player.sendMessage("");

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);

        spawnCollectEffect(gift);

        int collected = plugin.getPlayerDataManager().getCollectedCount(player.getUniqueId());
        int total = plugin.getGiftManager().getGifts().size();

        if (collected >= 15) {
            onAllGiftsCollected(player);
        } else {
            player.sendMessage("§7Прогресс: §e" + collected + "§7/§e" + total + " §7подарков");
        }
    }

    private void onAllGiftsCollected(Player player) {
        String cmd = plugin.getConfig()
            .getString("all-gifts-command", "")
            .replace("%player%", player.getName());

        if (!cmd.isEmpty()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }

        String broadcast = plugin.getConfig()
            .getString("broadcast-message",
                "§6✦✦✦ §b%player% §eсобрал все §615 §eподарков и получил донат §b✦ Пегас §e! §6✦✦✦")
            .replace("%player%", player.getName());
        Bukkit.broadcastMessage(broadcast);

        player.sendMessage("");
        player.sendMessage("§6§l★★★ §a§lПОЗДРАВЛЯЕМ! §6§l★★★");
        player.sendMessage("§aВы собрали все §e15 §aподарков!");
        player.sendMessage("§aВам выдан донат §b§l✦ Пегас§a!");
        player.sendMessage("");

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
    }

    private void spawnCollectEffect(Gift gift) {
        if (!gift.isValid()) return;
        org.bukkit.Location loc = gift.getBaseLocation();
        loc.add(0, 1.5, 0);
        loc.getWorld().spawnParticle(org.bukkit.Particle.FIREWORKS_SPARK, loc, 40, 0.3, 0.3, 0.3, 0.1);
        loc.getWorld().spawnParticle(org.bukkit.Particle.END_ROD, loc, 20, 0.3, 0.3, 0.3, 0.05);
    }
}
