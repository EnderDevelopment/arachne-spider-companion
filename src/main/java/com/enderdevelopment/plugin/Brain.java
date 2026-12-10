package com.enderdevelopment.plugin;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.entity.Spider;
import org.bukkit.inventory.ItemStack;

/**
 * Verity's "brain": rule-based conversation, creative-mode command execution
 * and direct world interaction (building, lighting, clearing).
 */
public final class Brain {

    private static final int CLEAR_RADIUS = 3;

    /** Returns Verity's reply to a player message, performing any requested action. */
    public String think(String raw, Player player, Spider spider) {
        String msg = raw.toLowerCase().trim();

        if (isGreeting(msg)) {
            return "Hello, " + player.getName() + ". I can build, light your way, control time and weather, and change your game mode. Just ask.";
        }
        if (msg.contains("help") || msg.contains("what can you do")) {
            return "Try: \"build a house\", \"place torches\", \"clear area\", \"time day\", \"time night\", \"weather clear\", \"weather rain\", \"creative mode\", \"survival mode\", \"give diamonds\".";
        }
        if (msg.contains("how are you")) {
            return "All eight legs operational. Thanks for asking!";
        }
        if (msg.contains("thank")) {
            return "Anytime. Companion service is what I am for.";
        }
        if (msg.contains("build") && (msg.contains("house") || msg.contains("home") || msg.contains("hut"))) {
            buildHouse(player, spider);
            return "Building a small house in front of you. Five by five, oak and glass, with a roof.";
        }
        if (msg.contains("torch") || msg.contains("light")) {
            int placed = placeTorches(player, spider);
            return "Placed " + placed + " torches around you. The night should keep its distance.";
        }
        if (msg.contains("clear") && (msg.contains("area") || msg.contains("space") || msg.contains("ground"))) {
            int removed = clearArea(player);
            return "Cleared " + removed + " blocks in a " + (CLEAR_RADIUS * 2 + 1) + "x" + (CLEAR_RADIUS * 2 + 1) + " area. Fresh canvas.";
        }
        if (msg.contains("tower")) {
            int height = buildTower(player);
            return "Raised a " + height + "-block stone brick tower beside you. Good vantage point.";
        }
        if (msg.contains("time") && (msg.contains("day") || msg.contains("sun") || msg.contains("morning"))) {
            player.getWorld().setTime(1000);
            return "Set the time to day. The sun is up.";
        }
        if (msg.contains("time") && (msg.contains("night") || msg.contains("moon") || msg.contains("sunset"))) {
            player.getWorld().setTime(13000);
            return "Night falls. Stay close — I will watch for mobs.";
        }
        if (msg.contains("weather") && (msg.contains("clear") || msg.contains("sun"))) {
            player.getWorld().setStorm(false);
            player.getWorld().setThundering(false);
            return "Cleared the weather. Blue skies.";
        }
        if (msg.contains("weather") && (msg.contains("rain") || msg.contains("storm"))) {
            player.getWorld().setStorm(true);
            return "Summoned rain. Cosy.";
        }
        if (msg.contains("creative") || msg.contains("gamemode creative")) {
            setMode(player, GameMode.CREATIVE);
            return "You are in creative mode. Fly free.";
        }
        if (msg.contains("survival")) {
            setMode(player, GameMode.SURVIVAL);
            return "Survival mode. Be careful out there.";
        }
        if (msg.contains("give") || msg.contains("diamond") || msg.contains("item")) {
            int amount = giveItems(player, msg);
            return "Gave you " + amount + " items. Do not spend them all at once.";
        }
        if (msg.contains("follow") || msg.contains("come") || msg.contains("here")) {
            return "I am following you. Say /verity come if I fall behind.";
        }
        if (msg.contains("sit") || msg.contains("stay") || msg.contains("wait")) {
            return "I will hold this position. Wander off and I will still catch up.";
        }
        if (msg.contains("spider")) {
            return "A human mind in a spider body — the best of both worlds. Eight eyes on everything.";
        }
        return "I am not sure how to do that yet. Say \"help\" to see what I can do.";
    }

    private boolean isGreeting(String msg) {
        return msg.equals("hi") || msg.equals("hello") || msg.equals("hey")
                || msg.startsWith("hi ") || msg.startsWith("hello") || msg.startsWith("hey");
    }

    private void setMode(Player player, GameMode mode) {
        player.setGameMode(mode);
        player.sendMessage(net.kyori.adventure.text.Component.text("Game mode set to " + mode.name().toLowerCase() + ".")
                .color(net.kyori.adventure.text.format.NamedTextColor.GRAY));
    }

    private int giveItems(Player player, String msg) {
        ItemStack stack;
        if (msg.contains("diamond")) {
            stack = new ItemStack(Material.DIAMOND, 8);
        } else if (msg.contains("torch")) {
            stack = new ItemStack(Material.TORCH, 16);
        } else if (msg.contains("food") || msg.contains("bread")) {
            stack = new ItemStack(Material.BREAD, 8);
        } else {
            stack = new ItemStack(Material.CHEST, 4);
        }
        player.getInventory().addItem(stack).values()
                .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        return stack.getAmount();
    }

    private void buildHouse(Player player, Spider spider) {
        World world = player.getWorld();
        Location base = player.getLocation().clone()
                .add(player.getLocation().getDirection().setY(0).normalize().multiply(6));
        base = world.getHighestBlockAt(base).getLocation();
        int bx = base.getBlockX();
        int by = base.getBlockY();
        int bz = base.getBlockZ();

        // Floor
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                world.getBlockAt(bx + x, by - 1, bz + z).setType(Material.STONE);
            }
        }
        // Walls and doorway (front z = +2)
        for (int y = 0; y <= 2; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    boolean edge = Math.abs(x) == 2 || Math.abs(z) == 2;
                    boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
                    Block block = world.getBlockAt(bx + x, by + y, bz + z);
                    if (!edge) {
                        block.setType(Material.AIR);
                        continue;
                    }
                    boolean door = z == 2 && Math.abs(x) <= 1 && y <= 1;
                    if (door) {
                        block.setType(Material.AIR);
                    } else if (y == 1 && (Math.abs(z) == 2 && Math.abs(x) == 1 || Math.abs(x) == 2 && Math.abs(z) == 1)) {
                        block.setType(Material.GLASS_PANE);
                    } else {
                        block.setType(corner ? Material.OAK_LOG : Material.OAK_PLANKS);
                    }
                }
            }
        }
        // Roof
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                world.getBlockAt(bx + x, by + 3, bz + z).setType(Material.OAK_SLAB);
            }
        }
        // Interior light and entrance platform
        world.getBlockAt(bx, by + 2, bz).setType(Material.SEA_LANTERN);
        world.getBlockAt(bx, by, bz + 3).setType(Material.OAK_PLANKS);
        world.getBlockAt(bx, by - 1, bz + 3).setType(Material.STONE);
    }

    private int placeTorches(Player player, Spider spider) {
        World world = player.getWorld();
        Location center = player.getLocation().clone();
        int placed = 0;
        int[][] offsets = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}, {4, 4}, {-4, -4}, {4, -4}, {-4, 4}, {0, 0}};
        for (int[] off : offsets) {
            Block ground = world.getHighestBlockAt(center.getBlockX() + off[0], center.getBlockZ() + off[1]);
            Block above = ground.getRelative(BlockFace.UP);
            if (above.getType().isAir() && ground.getType().isSolid()) {
                above.setType(Material.TORCH);
                placed++;
            }
        }
        return placed;
    }

    private int clearArea(Player player) {
        World world = player.getWorld();
        Location center = player.getLocation().clone();
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        int removed = 0;
        for (int x = -CLEAR_RADIUS; x <= CLEAR_RADIUS; x++) {
            for (int z = -CLEAR_RADIUS; z <= CLEAR_RADIUS; z++) {
                for (int y = 1; y <= 3; y++) {
                    Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                    if (!block.getType().isAir()) {
                        block.setType(Material.AIR);
                        removed++;
                    }
                }
            }
        }
        return removed;
    }

    private int buildTower(Player player) {
        World world = player.getWorld();
        Location side = player.getLocation().clone()
                .add(player.getLocation().getDirection().setY(0).normalize().multiply(3));
        Block base = world.getHighestBlockAt(side).getRelative(BlockFace.UP);
        int height = 10;
        for (int y = 0; y < height; y++) {
            base.getRelative(0, y, 0).setType(Material.STONE_BRICKS);
        }
        base.getRelative(0, height, 0).setType(Material.CAMPFIRE);
        return height;
    }
}
