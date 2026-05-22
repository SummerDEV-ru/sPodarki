package su.saminolov;

import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;

public class Gift {

    private final int id;
    private Location baseLocation;
    private ArmorStand bodyStand;
    private ArmorStand holoStand;

    public Gift(int id, Location baseLocation) {
        this.id = id;
        this.baseLocation = baseLocation.clone();
    }

    public int getId() { return id; }

    public Location getBaseLocation() { return baseLocation.clone(); }
    public void setBaseLocation(Location location) { this.baseLocation = location.clone(); }

    public ArmorStand getBodyStand() { return bodyStand; }
    public void setBodyStand(ArmorStand bodyStand) { this.bodyStand = bodyStand; }

    public ArmorStand getHoloStand() { return holoStand; }
    public void setHoloStand(ArmorStand holoStand) { this.holoStand = holoStand; }

    public boolean isValid() {
        return bodyStand != null && bodyStand.isValid();
    }

    public void remove() {
        if (bodyStand != null && bodyStand.isValid()) bodyStand.remove();
        if (holoStand != null && holoStand.isValid()) holoStand.remove();
        bodyStand = null;
        holoStand = null;
    }
}
