package de.robinbr26.antidupe;

import de.robinbr26.antidupe.listener.PistonDupeListener;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class AntiDupe extends JavaPlugin {

    private static AntiDupe instance;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        getServer().getPluginManager().registerEvents(new PistonDupeListener(this), this);

        getLogger().info("AntiDupe enabled - Rail/Carpet dupe protection active");
    }

    @Override
    public void onDisable() {
        getLogger().info("AntiDupe disabled");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("antidupe")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                if (sender.hasPermission("antidupe.reload")) {
                    reloadConfig();
                    sender.sendMessage("§a[AntiDupe] Configuration reloaded!");
                    return true;
                } else {
                    sender.sendMessage("§c[AntiDupe] No permission!");
                    return true;
                }
            }
            sender.sendMessage("§e[AntiDupe] Usage: /antidupe reload");
            return true;
        }
        return false;
    }

    public static AntiDupe getInstance() {
        return instance;
    }
}
