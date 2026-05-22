package su.saminolov;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private final PodarokPlugin plugin;
    private final File dataFile;

    // playerUUID -> giftId -> кол-во кликов
    private final Map<UUID, Map<Integer, Integer>> clicks = new HashMap<>();

    public PlayerDataManager(PodarokPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать data.yml: " + e.getMessage());
                return;
            }
        }

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(dataFile);

        for (String uuidStr : cfg.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                Map<Integer, Integer> map = new HashMap<>();
                if (cfg.isConfigurationSection(uuidStr)) {
                    for (String giftIdStr : cfg.getConfigurationSection(uuidStr).getKeys(false)) {
                        map.put(Integer.parseInt(giftIdStr), cfg.getInt(uuidStr + "." + giftIdStr));
                    }
                }
                clicks.put(uuid, map);
            } catch (Exception e) {
                plugin.getLogger().warning("Ошибка загрузки данных для UUID: " + uuidStr);
            }
        }

        plugin.getLogger().info("Загружены данные " + clicks.size() + " игроков.");
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, Map<Integer, Integer>> entry : clicks.entrySet()) {
            for (Map.Entry<Integer, Integer> sub : entry.getValue().entrySet()) {
                cfg.set(entry.getKey().toString() + "." + sub.getKey(), sub.getValue());
            }
        }
        try {
            cfg.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить data.yml: " + e.getMessage());
        }
    }

    public int addClick(UUID uuid, int giftId) {
        int required = plugin.getConfig().getInt("clicks-required", 15);
        clicks.computeIfAbsent(uuid, k -> new HashMap<>());
        int current = clicks.get(uuid).getOrDefault(giftId, 0);
        if (current >= required) return -1;
        current++;
        clicks.get(uuid).put(giftId, current);
        return current;
    }

    public int getClicks(UUID uuid, int giftId) {
        return clicks.getOrDefault(uuid, Collections.emptyMap()).getOrDefault(giftId, 0);
    }

    public boolean hasCollected(UUID uuid, int giftId) {
        int required = plugin.getConfig().getInt("clicks-required", 15);
        return getClicks(uuid, giftId) >= required;
    }

    public int getCollectedCount(UUID uuid) {
        int required = plugin.getConfig().getInt("clicks-required", 15);
        Map<Integer, Integer> playerMap = clicks.getOrDefault(uuid, Collections.emptyMap());
        int count = 0;
        for (int c : playerMap.values()) {
            if (c >= required) count++;
        }
        return count;
    }

    public void resetPlayer(UUID uuid) {
        clicks.remove(uuid);
    }

    public void resetGift(UUID uuid, int giftId) {
        if (clicks.containsKey(uuid)) {
            clicks.get(uuid).remove(giftId);
        }
    }
}
