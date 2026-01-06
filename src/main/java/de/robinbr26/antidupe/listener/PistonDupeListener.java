package de.robinbr26.antidupe.listener;

import de.robinbr26.antidupe.AntiDupe;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PistonDupeListener implements Listener {

    private final AntiDupe plugin;
    private final File logFile;

    public PistonDupeListener(AntiDupe plugin) {
        this.plugin = plugin;
        this.logFile = new File(plugin.getDataFolder(), "violations.log");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        handlePistonEvent(event.getBlock(), event.getBlocks(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        handlePistonEvent(event.getBlock(), event.getBlocks(), event);
    }

    private void handlePistonEvent(Block piston, List<Block> movedBlocks, org.bukkit.event.Cancellable event) {
        if (movedBlocks.isEmpty()) {
            return;
        }

        boolean hasRailOrCarpet = false;
        boolean hasSlimeBlock = false;
        List<Block> slimeBlocks = new ArrayList<>();

        for (Block block : movedBlocks) {
            Material type = block.getType();

            if (isRailOrCarpet(type)) {
                hasRailOrCarpet = true;
            }

            if (type == Material.SLIME_BLOCK) {
                hasSlimeBlock = true;
                slimeBlocks.add(block);
            }
        }

        if (hasRailOrCarpet && hasSlimeBlock) {
            event.setCancelled(true);

            Player nearestPlayer = findNearestPlayer(piston.getLocation());
            String playerName = nearestPlayer != null ? nearestPlayer.getName() : "Unknown";

            Location loc = piston.getLocation();
            int x = loc.getBlockX();
            int y = loc.getBlockY();
            int z = loc.getBlockZ();

            for (Block slime : slimeBlocks) {
                slime.setType(Material.AIR);
            }

            sendNotifications(playerName, x, y, z);
        }
    }

    private boolean isRailOrCarpet(Material type) {
        String name = type.name();
        return name.equals("RAIL")
                || name.equals("POWERED_RAIL")
                || name.equals("DETECTOR_RAIL")
                || name.equals("ACTIVATOR_RAIL")
                || name.endsWith("_CARPET");
    }

    private Player findNearestPlayer(Location location) {
        Player nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Player player : location.getWorld().getPlayers()) {
            double distance = player.getLocation().distanceSquared(location);
            if (distance < nearestDistance && distance <= 256) {
                nearestDistance = distance;
                nearest = player;
            }
        }

        return nearest;
    }

    private String getTimestamp() {
        String format = plugin.getConfig().getString("messages.timestamp-format", "HH:mm dd.MM.yyyy");
        String timezone = plugin.getConfig().getString("messages.timezone", "Europe/Berlin");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        ZoneId zoneId = ZoneId.of(timezone);
        return ZonedDateTime.now(zoneId).format(formatter);
    }

    private void sendNotifications(String playerName, int x, int y, int z) {
        String timestamp = getTimestamp();

        String consoleMessage = plugin.getConfig().getString("messages.console",
                "[AntiDupe] Prevented rail/carpet dupe by %player% at %x%, %y%, %z% - Slime blocks destroyed");
        consoleMessage = formatMessage(consoleMessage, playerName, x, y, z) + " (timestamp: " + timestamp + ")";
        plugin.getLogger().warning(consoleMessage);

        if (plugin.getConfig().getBoolean("settings.log-to-file", true)) {
            logToFile(consoleMessage);
        }

        if (plugin.getConfig().getBoolean("settings.broadcast-enabled", true)) {
            String broadcastMessage = plugin.getConfig().getString("messages.broadcast",
                    "&c[AntiDupe] &eDupe attempt by &c%player% &eat &c%x%, %y%, %z% &e- Prevented!");
            broadcastMessage = formatMessage(broadcastMessage, playerName, x, y, z) + " &7(timestamp: " + timestamp
                    + ")";

            boolean broadcastToAll = plugin.getConfig().getBoolean("settings.broadcast-to-all", false);
            String permission = plugin.getConfig().getString("settings.broadcast-permission", "antidupe.notify");

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (broadcastToAll || player.hasPermission(permission)) {
                    player.sendMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(broadcastMessage));
                }
            }
        }

        if (plugin.getConfig().getBoolean("punishment.enabled", false)) {
            String command = plugin.getConfig().getString("punishment.command", "");
            if (!command.isEmpty()) {
                command = command.replace("%player%", playerName);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
            }
        }
    }

    private void logToFile(String message) {
        try {
            if (!logFile.exists()) {
                logFile.getParentFile().mkdirs();
                logFile.createNewFile();
            }
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
                writer.write(message);
                writer.newLine();
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to write to violations.log: " + e.getMessage());
        }
    }

    private String formatMessage(String message, String playerName, int x, int y, int z) {
        return message
                .replace("%player%", playerName)
                .replace("%x%", String.valueOf(x))
                .replace("%y%", String.valueOf(y))
                .replace("%z%", String.valueOf(z));
    }
}
