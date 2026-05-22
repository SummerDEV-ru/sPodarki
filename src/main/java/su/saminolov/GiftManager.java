package su.saminolov;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class GiftManager {

    private final PodarokPlugin plugin;
    private final Map<Integer, Gift> gifts = new LinkedHashMap<>();
    private BukkitTask animationTask;

    public GiftManager(PodarokPlugin plugin) {
        this.plugin = plugin;
    }

    public void spawnAllGifts() {
        removeAllGifts();

        int count = 0;
        for (int i = 1; i <= 15; i++) {
            String path = "gifts." + i;
            if (!plugin.getConfig().contains(path + ".world")) continue;

            String worldName = plugin.getConfig().getString(path + ".world");
            double x = plugin.getConfig().getDouble(path + ".x");
            double y = plugin.getConfig().getDouble(path + ".y");
            double z = plugin.getConfig().getDouble(path + ".z");

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                plugin.getLogger().warning("Мир '" + worldName + "' не найден для подарка #" + i);
                continue;
            }

            spawnGift(i, new Location(world, x, y, z));
            count++;
        }

        startAnimation();
        plugin.getLogger().info("Заспавнено подарков: " + count);
    }

    public Gift spawnGift(int id, Location loc) {
        Gift gift = new Gift(id, loc);

        // Невидимая стойка для отображения коробки (шлем = блок)
        Location bodyLoc = loc.clone();
        ArmorStand body = (ArmorStand) bodyLoc.getWorld().spawnEntity(bodyLoc, EntityType.ARMOR_STAND);
        body.setVisible(false);
        body.setGravity(false);
        body.setBasePlate(false);
        body.setArms(false);
        body.setCustomNameVisible(false);
        body.setInvulnerable(true);
        body.setHelmet(new ItemStack(getMaterial()));

        // Голограмма — невидимая стойка с текстом
        Location holoLoc = loc.clone().add(0, 2.3, 0);
        ArmorStand holo = (ArmorStand) holoLoc.getWorld().spawnEntity(holoLoc, EntityType.ARMOR_STAND);
        holo.setVisible(false);
        holo.setGravity(false);
        holo.setMarker(true);
        holo.setCustomNameVisible(true);
        holo.setCustomName("§6★ §eПодарок #" + id + " §6★");
        holo.setInvulnerable(true);

        gift.setBodyStand(body);
        gift.setHoloStand(holo);
        gifts.put(id, gift);
        return gift;
    }

    private Material getMaterial() {
        String mat = plugin.getConfig().getString("gift-material", "LIME_SHULKER_BOX");
        try {
            return Material.valueOf(mat.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Неверный материал '" + mat + "', использую LIME_SHULKER_BOX");
            return Material.LIME_SHULKER_BOX;
        }
    }

    private void startAnimation() {
        if (animationTask != null && !animationTask.isCancelled()) {
            animationTask.cancel();
        }

        animationTask = new BukkitRunnable() {
            private double tick = 0;

            @Override
            public void run() {
                if (gifts.isEmpty()) return;
                tick += 0.07;

                for (Gift gift : gifts.values()) {
                    if (!gift.isValid()) continue;

                    double yOff = Math.sin(tick) * 0.18;
                    Location base = gift.getBaseLocation();

                    gift.getBodyStand().teleport(base.clone().add(0, yOff, 0));

                    ArmorStand holo = gift.getHoloStand();
                    if (holo != null && holo.isValid()) {
                        holo.teleport(base.clone().add(0, 2.3 + yOff, 0));
                    }

                    // Частицы: белые искры
                    if (Math.random() < 0.30) {
                        base.getWorld().spawnParticle(
                            Particle.END_ROD,
                            base.clone().add(
                                (Math.random() - 0.5) * 0.8,
                                1.4 + yOff + (Math.random() * 0.4),
                                (Math.random() - 0.5) * 0.8
                            ),
                            1, 0, 0, 0, 0.015
                        );
                    }

                    // Частицы: синие порталные
                    if (Math.random() < 0.15) {
                        base.getWorld().spawnParticle(
                            Particle.PORTAL,
                            base.clone().add(
                                (Math.random() - 0.5) * 0.6,
                                1.4 + yOff,
                                (Math.random() - 0.5) * 0.6
                            ),
                            2, 0.1, 0.1, 0.1, 0
                        );
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    public void removeAllGifts() {
        if (animationTask != null && !animationTask.isCancelled()) {
            animationTask.cancel();
            animationTask = null;
        }
        for (Gift gift : gifts.values()) gift.remove();
        gifts.clear();
    }

    public Gift getGiftByEntity(org.bukkit.entity.Entity entity) {
        for (Gift gift : gifts.values()) {
            if (entity.equals(gift.getBodyStand())) return gift;
        }
        return null;
    }

    public void setGiftLocation(int id, Location location) {
        String path = "gifts." + id;
        plugin.getConfig().set(path + ".world", location.getWorld().getName());
        plugin.getConfig().set(path + ".x", location.getX());
        plugin.getConfig().set(path + ".y", location.getY());
        plugin.getConfig().set(path + ".z", location.getZ());
        plugin.saveConfig();

        if (gifts.containsKey(id)) {
            gifts.get(id).remove();
            gifts.remove(id);
        }
        spawnGift(id, location);
    }

    public Map<Integer, Gift> getGifts() { return gifts; }

    public Collection<Gift> getAllGifts() { return gifts.values(); }
}
