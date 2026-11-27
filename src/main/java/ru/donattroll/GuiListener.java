package ru.donattroll;

import org.bukkit.Bukkit;
import org.bukkit.Material;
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
            if (clicked == null || clicked.getType() == Material.AIR) return;

            if (event.getRawSlot() == 49) {
                TrollCommand.openGarageMenu(admin);
                return;
            }

            if (!(clicked.getItemMeta() instanceof SkullMeta skull) || skull.getOwningPlayer() == null) return;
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

        if (title.contains("Гараж техники")) {
            event.setCancelled(true);
            int slot = event.getRawSlot();
            if (slot < 0 || slot >= 36) return;

            if (slot == 31) {
                TrollCommand.openPlayerSelector(admin);
                return;
            }

            switch (slot) {
                case 10 -> {
                    admin.closeInventory();
                    sendVehicleNotice(admin, "Тяжёлый Танк");
                    TrollAnimations.startDrivableVehicle(plugin, admin, TrollAnimations.VehicleType.TANK);
                }
                case 12 -> {
                    admin.closeInventory();
                    sendVehicleNotice(admin, "Мотоцикл");
                    TrollAnimations.startDrivableVehicle(plugin, admin, TrollAnimations.VehicleType.MOTORCYCLE);
                }
                case 14 -> {
                    admin.closeInventory();
                    sendVehicleNotice(admin, "Спорткар");
                    TrollAnimations.startDrivableVehicle(plugin, admin, TrollAnimations.VehicleType.SPORT_CAR);
                }
                case 16 -> {
                    admin.closeInventory();
                    sendVehicleNotice(admin, "Боевой Вертолёт");
                    TrollAnimations.startDrivableVehicle(plugin, admin, TrollAnimations.VehicleType.HELICOPTER);
                }
                case 21 -> {
                    admin.closeInventory();
                    sendVehicleNotice(admin, "Бусик ТЦК");
                    TrollAnimations.startDrivableVehicle(plugin, admin, TrollAnimations.VehicleType.TCK_BUS);
                }
                case 23 -> {
                    admin.closeInventory();
                    sendVehicleNotice(admin, "Машина Психбольницы");
                    TrollAnimations.startDrivableVehicle(plugin, admin, TrollAnimations.VehicleType.PSY_VAN);
                }
            }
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
                    sendNotice(admin, target, "Бусик ТЦК (3 типа + захват)");
                    TrollAnimations.startCrewCaptureBus(plugin, target, true);
                }
                case 14 -> {
                    admin.closeInventory();
                    sendNotice(admin, target, "Психбольница (3 типа + захват)");
                    TrollAnimations.startCrewCaptureBus(plugin, target, false);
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

    private void sendVehicleNotice(Player admin, String vehicle) {
        String msg = plugin.msg("vehicle-spawned")
                .replace("%vehicle%", vehicle);
        admin.sendMessage(msg);
    }
}
