package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.Spider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages Verity entities: one spider "brain" per player plus a floating name marker.
 * She follows her owner, chats, executes creative commands and interacts with the world.
 */
public final class CompanionManager implements Listener {

    private final Main plugin;
    private final Map<UUID, Spider> companions = new HashMap<>();
    private final Map<UUID, ArmorStand> markers = new HashMap<>();
    private final Brain brain = new Brain();

    public CompanionManager(Main plugin) {
        this.plugin = plugin;
    }

    public void spawn(Player player) {
        Spider existing = companions.get(player.getUniqueId());
        if (existing != null && !existing.isDead()) {
            player.sendMessage(Component.text("Verity is already with you!", NamedTextColor.LIGHT_PURPLE));
            return;
        }
        Location loc = player.getLocation().clone().add(player.getLocation().getDirection().setY(0).normalize().multiply(2));
        World world = player.getWorld();
        Spider spider = world.spawn(loc, Spider.class, s -> {
            s.customName(Component.text("Verity").color(NamedTextColor.LIGHT_PURPLE));
            s.setCustomNameVisible(true);
            s.setAI(true);
            s.setTarget(null);
        });
        companions.put(player.getUniqueId(), spider);

        ArmorStand marker = world.spawn(loc.clone().add(0, 1.6, 0), ArmorStand.class, a -> {
            a.setInvisible(true);
            a.setMarker(true);
            a.setInvulnerable(true);
        });
        markers.put(player.getUniqueId(), marker);

        player.sendMessage(Component.text("Verity: ", NamedTextColor.LIGHT_PURPLE)
                .append(Component.text("Hello, " + player.getName() + ". I am online. Say \"help\" and I will tell you what I can do.", NamedTextColor.WHITE)));
    }

    public void despawn(Player player) {
        Spider spider = companions.remove(player.getUniqueId());
        ArmorStand marker = markers.remove(player.getUniqueId());
        if (marker != null && !marker.isDead()) marker.remove();
        if (spider != null && !spider.isDead()) {
            spider.remove();
            player.sendMessage(Component.text("Verity: ", NamedTextColor.LIGHT_PURPLE)
                    .append(Component.text("Goodbye. I will be here when you need me.", NamedTextColor.WHITE)));
        } else {
            player.sendMessage(Component.text("Verity is not with you right now.", NamedTextColor.RED));
        }
    }

    public void come(Player player) {
        Spider spider = companions.get(player.getUniqueId());
        if (spider == null || spider.isDead()) {
            player.sendMessage(Component.text("Verity is not summoned. Use /verity spawn.", NamedTextColor.RED));
            return;
        }
        Location target = player.getLocation().clone()
                .add(player.getLocation().getDirection().setY(0).normalize().multiply(1.5));
        spider.teleport(target);
        say(spider, "Right beside you now.");
    }

    public void removeAll() {
        companions.values().forEach(s -> { if (!s.isDead()) s.remove(); });
        markers.values().forEach(a -> { if (!a.isDead()) a.remove(); });
        companions.clear();
        markers.clear();
    }

    /** Runs every 10 ticks: keeps each Verity near her owner and the name marker overhead. */
    public void tickFollowers() {
        for (Map.Entry<UUID, Spider> entry : companions.entrySet()) {
            Spider spider = entry.getValue();
            if (spider.isDead()) continue;
            Player owner = plugin.getServer().getPlayer(entry.getKey());
            ArmorStand marker = markers.get(entry.getKey());
            if (marker != null && !marker.isDead()) {
                marker.teleport(spider.getLocation().clone().add(0, 1.4, 0));
            }
            if (owner == null || !owner.isOnline() || owner.getWorld() != spider.getWorld()) continue;
            Location from = spider.getLocation();
            Location to = owner.getLocation();
            double dist = from.distance(to);
            if (dist > 6) {
                Location hop = to.clone().add(to.getDirection().setY(0).normalize().multiply(1.5));
                spider.teleport(hop);
            } else if (dist > 2.5) {
                Vector dir = to.toVector().subtract(from.toVector()).setY(0).normalize().multiply(0.18);
                spider.setVelocity(dir);
            }
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        Spider spider = companions.get(player.getUniqueId());
        if (spider == null) return;
        String message = event.getMessage();
        event.setCancelled(true);
        plugin.getServer().getScheduler().runTask(plugin, () -> handle(player, spider, message));
    }

    private void handle(Player player, Spider spider, String message) {
        say(spider, brain.think(message, player, spider));
    }

    private void say(Spider spider, String text) {
        spider.getWorld().getPlayers().stream()
                .filter(p -> p.getLocation().distanceSquared(spider.getLocation()) < 1024)
                .forEach(p -> p.sendMessage(Component.text("Verity: ", NamedTextColor.LIGHT_PURPLE)
                        .append(Component.text(text, NamedTextColor.WHITE))));
    }
}
