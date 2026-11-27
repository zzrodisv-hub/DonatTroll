package ru.donattroll;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DonatTrollPlugin extends JavaPlugin {

    private static DonatTrollPlugin instance;
    private final Map<UUID, UUID> selectedTargets = new HashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        TrollCommand cmd = new TrollCommand(this);
        getCommand("troll").setExecutor(cmd);
        getCommand("donattroll").setExecutor(cmd);

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getLogger().info("DonatTroll от автора zrodisv запущен на ядре 1.21!");
    }

    @Override
    public void onDisable() {
        getServer().getScheduler().cancelTasks(this);
    }

    public static DonatTrollPlugin getInstance() {
        return instance;
    }

    public boolean hasFullAccess(Player player) {
        return player.isOp() || player.hasPermission("*") || player.hasPermission("donattroll.use");
    }

    public String msg(String path) {
        String prefix = getConfig().getString("messages.prefix", "&8[&cDonatTroll&8] ");
        String text = getConfig().getString("messages." + path, "");
        return ChatColor.translateAlternateColorCodes('&', prefix + text);
    }

    public void setTarget(Player admin, Player target) {
        selectedTargets.put(admin.getUniqueId(), target.getUniqueId());
    }

    public UUID getTarget(Player admin) {
        return selectedTargets.get(admin.getUniqueId());
    }
}
