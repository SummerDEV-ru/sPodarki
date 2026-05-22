package su.saminolov;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class PodarokPlugin extends JavaPlugin {

    private static PodarokPlugin instance;
    private GiftManager giftManager;
    private PlayerDataManager playerDataManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        playerDataManager = new PlayerDataManager(this);
        playerDataManager.load();

        giftManager = new GiftManager(this);
        giftManager.spawnAllGifts();

        getServer().getPluginManager().registerEvents(new GiftListener(this), this);

        GiftCommand cmd = new GiftCommand(this);
        getCommand("podarok").setExecutor(cmd);
        getCommand("podarok").setTabCompleter(cmd);

        // Автосохранение каждые 5 минут
        new BukkitRunnable() {
            @Override
            public void run() {
                playerDataManager.save();
            }
        }.runTaskTimerAsynchronously(this, 6000L, 6000L);

        getLogger().info("sPodarok by Saminolov (t.me/SummerDEV) включён! Загружено подарков: " + giftManager.getGifts().size());
    }

    @Override
    public void onDisable() {
        if (giftManager != null) giftManager.removeAllGifts();
        if (playerDataManager != null) playerDataManager.save();
        getLogger().info("sPodarok выключён!");
    }

    public static PodarokPlugin getInstance() { return instance; }
    public GiftManager getGiftManager() { return giftManager; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
}
