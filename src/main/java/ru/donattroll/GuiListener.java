package ru.donattroll;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.UUID;

public class GuiListener implements Listener {

    private final DonatTrollPlugin plugin;

    public GuiListener(DonatTrollPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player admin)) return;
        String title = event.getView().getTitle();

        if (title.contains("Выбор жертвы")) {
            event.setCancelled(true);
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !(clicked.getItemMeta() instanceof SkullMeta skull)) return;

            if (skull.getOwningPlayer() == null) return;
            Player target = Bukkit.getPlayer(skull.getOwningPlayer().getUniqueId());
            if (target == null) {
                admin.sendMessage(plugin.msg("player-offline"));
                admin.closeInventory();
                return;
            }

            plugin.setTarget(admin, target);
            TrollCommand.openTrollMenu(admin, target);
            return;
        }

        if (title.contains("Троллинг:")) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot < 0 || slot >= 45) return;

            if (slot == 40) {
                TrollCommand.openPlayerSelector(admin);
                return;
            }

            UUID targetId = plugin.getTarget(admin);
            if (targetId == null) {
                admin.closeInventory();
                return;
            }

            Player target = Bukkit.getPlayer(targetId);
            if (target == null) {
                admin.sendMessage(plugin.msg("player-offline"));
                admin.closeInventory();
                return;
            }

            switch (slot) {
                case 10 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Управляемый Шахед");
                    TrollAnimations.startControllableShahed(plugin, admin, target);
                }
                case 12 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Бусик ТЦК");
                    TrollAnimations.startBusAnimation(plugin, target, true);
                }
                case 14 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Машина Психбольницы");
                    TrollAnimations.startBusAnimation(plugin, target, false);
                }
                case 16 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Боевой Вертолёт");
                    TrollAnimations.startHelicopter(plugin, target);
                }
                case 20 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Баллистическая Ракета");
                    TrollAnimations.startRocket(plugin, target, false);
                }
                case 22 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "ЯДЕРНАЯ РАКЕТА");
                    TrollAnimations.startRocket(plugin, target, true);
                }
                case 24 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Бешеный Спорткар");
                    TrollAnimations.startSportCar(plugin, target);
                }
                case 30 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Анимация Бана");
                    TrollAnimations.startBanAnimation(plugin, target);
                }
                case 32 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Анимация Кика");
                    TrollAnimations.startKickAnimation(plugin, target);
                }
            }
        }
    }

    private void sendNotice(Player admin, Player target, String type) {
        String msg = plugin.msg("troll-started")
                .replace("%type%", type)
                .replace("%target%", target.getName());
        admin.sendMessage(msg);
    }
}
