package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private CompanionManager manager;

    @Override
    public void onEnable() {
        manager = new CompanionManager(this);
        getServer().getPluginManager().registerEvents(manager, this);
        Bukkit.getScheduler().runTaskTimer(this, manager::tickFollowers, 20L, 10L);
        getLogger().info("Verity AI companion enabled.");
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.removeAll();
        }
        getLogger().info("Verity AI companion disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(command.getName().equalsIgnoreCase("verity"))) {
            return false;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use Verity.", NamedTextColor.RED));
            return true;
        }
        String sub = args.length == 0 ? "help" : args[0].toLowerCase();
        switch (sub) {
            case "spawn" -> manager.spawn(player);
            case "despawn" -> manager.despawn(player);
            case "come" -> manager.come(player);
            case "help" -> sendHelp(player);
            default -> player.sendMessage(Component.text("Unknown subcommand. Try /verity help.", NamedTextColor.RED));
        }
        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage(Component.text("Verity — your AI companion", NamedTextColor.LIGHT_PURPLE));
        player.sendMessage(Component.text("/verity spawn", NamedTextColor.YELLOW)
                .append(Component.text(" — summon Verity beside you", NamedTextColor.GRAY)));
        player.sendMessage(Component.text("/verity come", NamedTextColor.YELLOW)
                .append(Component.text(" — call her to you", NamedTextColor.GRAY)));
        player.sendMessage(Component.text("/verity despawn", NamedTextColor.YELLOW)
                .append(Component.text(" — dismiss her", NamedTextColor.GRAY)));
        player.sendMessage(Component.text("Chat: say hi, build a house, time night, give diamonds, place torches, clear area...", NamedTextColor.GRAY));
    }
}
