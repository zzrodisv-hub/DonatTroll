package ru.donattroll;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;

public class TrollCommand implements CommandExecutor {

    private final DonatTrollPlugin plugin;

    public TrollCommand(DonatTrollPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (label.equalsIgnoreCase("donattroll") || label.equalsIgnoreCase("donat:troll")
                || (args.length > 0 && args[0].equalsIgnoreCase("reload"))) {
            if (!sender.isOp() && !sender.hasPermission("*") && !sender.hasPermission("donattroll.reload")) {
                sender.sendMessage(plugin.msg("no-permission"));
                return true;
            }
            plugin.reloadConfig();
            sender.sendMessage(plugin.msg("reloaded"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Команда доступна только игрокам!");
            return true;
        }

        if (!plugin.hasFullAccess(player)) {
            player.sendMessage(plugin.msg("no-permission"));
            return true;
        }

        if (args.length > 0) {
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage(plugin.msg("player-offline"));
                return true;
            }
            plugin.setTarget(player, target);
            openTrollMenu(player, target);
        } else {
            openPlayerSelector(player);
        }
        return true;
    }

    public static void openPlayerSelector(Player admin) {
        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_RED + "§lDonatTroll §8| §0Выбор жертвы");

        int slot = 0;
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (slot >= 45) break;
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(target);
            meta.setDisplayName(ChatColor.YELLOW + "§l" + target.getName());
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Мир: " + ChatColor.WHITE + target.getWorld().getName(),
                    ChatColor.GRAY + "HP: " + ChatColor.RED + (int) target.getHealth() + "❤",
                    "",
                    ChatColor.GREEN + "▶ Нажмите, чтобы выбрать для троллинга"
            ));
            head.setItemMeta(meta);
            inv.setItem(slot++, head);
        }

        inv.setItem(49, createItem(Material.MINECART, "§6§l🚗 Личный транспорт (Кататься самому)", List.of(
                "§7Сесть за руль танка, мотоцикла,",
                "§7спорткара, бусика или вертолёта!",
                "",
                "§eНажмите, чтобы открыть гараж"
        )));

        admin.openInventory(inv);
    }

    public static void openGarageMenu(Player admin) {
        Inventory inv = Bukkit.createInventory(null, 36, ChatColor.DARK_GREEN + "§lDonatTroll §8| §0Гараж техники");

        ItemStack glass = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, glass);
        }

        inv.setItem(10, createItem(Material.GREEN_TERRACOTTA, "§2§l🛡 Тяжёлый Танк", List.of(
                "§7Гусеницы, башня и пушка!",
                "§7Управление взглядом, Shift — выход",
                "",
                "§eНажмите, чтобы сесть за руль"
        )));

        inv.setItem(12, createItem(Material.OBSIDIAN, "§8§l🏍 Мотоцикл", List.of(
                "§7Быстрый двухколёсный байк!",
                "§7Управление взглядом, Shift — выход",
                "",
                "§eНажмите, чтобы сесть за руль"
        )));

        inv.setItem(14, createItem(Material.RED_CONCRETE, "§c§l🏎 Спорткар", List.of(
                "§7Скоростной красный спорткар со спойлером!",
                "§7Управление взглядом, Shift — выход",
                "",
                "§eНажмите, чтобы сесть за руль"
        )));

        inv.setItem(16, createItem(Material.IRON_BLOCK, "§7§l🚁 Боевой Вертолёт", List.of(
                "§7Вращающийся винт и свободный полёт!",
                "§7Управление взглядом, Shift — выход",
                "",
                "§eНажмите, чтобы сесть в кабину"
        )));

        inv.setItem(21, createItem(Material.GREEN_CONCRETE, "§2§l🚐 Бусик ТЦК (Личный)", List.of(
                "§7Прокатитесь на бусике ТЦК сами!",
                "§7Управление взглядом, Shift — выход",
                "",
                "§eНажмите, чтобы сесть за руль"
        )));

        inv.setItem(23, createItem(Material.WHITE_CONCRETE, "§f§l🚑 Машина Психбольницы (Личная)", List.of(
                "§7Прокатитесь на машине психбольницы сами!",
                "§7Управление взглядом, Shift — выход",
                "",
                "§eНажмите, чтобы сесть за руль"
        )));

        inv.setItem(31, createItem(Material.ARROW, "§b« Назад к выбору игрока", List.of()));

        admin.openInventory(inv);
    }

    public static void openTrollMenu(Player admin, Player target) {
        Inventory inv = Bukkit.createInventory(null, 45, ChatColor.DARK_RED + "§lТроллинг: §4" + target.getName());

        ItemStack glass = createItem(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 45; i++) {
            inv.setItem(i, glass);
        }

        inv.setItem(10, createItem(Material.TNT_MINECART, "§c§l✈ Управляемый Шахед", List.of(
                "§7Вы садитесь на дрон-камикадзе!",
                "§7Управляйте полётом взглядом (мышкой).",
                "§7При подлёте к жертве — мощный взрыв!",
                "",
                "§eНажмите, чтобы запустить"
        )));

        inv.setItem(12, createItem(Material.GREEN_CONCRETE, "§2§l🚐 Бусик ТЦК (3 типа + захват)", List.of(
                "§7Подъезжает бусик ТЦК, выходят 3 типа,",
                "§7хватают игрока, сажают внутрь,",
                "§7увозят в небо и кикают!",
                "",
                "§eНажмите, чтобы вызвать"
        )));

        inv.setItem(14, createItem(Material.WHITE_CONCRETE, "§f§l🚑 Психбольница (3 типа + захват)", List.of(
                "§7Приезжает машина психбольницы с сиреной,",
                "§7выходят 3 санитара, берут игрока,",
                "§7сажают внутрь и увозят в дурку!",
                "",
                "§eНажмите, чтобы вызвать"
        )));

        inv.setItem(16, createItem(Material.IRON_BLOCK, "§7§l🚁 Боевой Вертолёт", List.of(
                "§7Над игроком зависает вертолёт с лопастями",
                "§7и начинает обстреливать его ракетами!",
                "",
                "§eНажмите, чтобы вызвать"
        )));

        inv.setItem(20, createItem(Material.FIREWORK_ROCKET, "§6§l🚀 Баллистическая Ракета", List.of(
                "§7С неба прямо на голову игрока падает",
                "§7огромная ракета с дымовым следом!",
                "",
                "§eНажмите, чтобы запустить"
        )));

        inv.setItem(22, createItem(Material.NETHER_STAR, "§4§l☢ ЯДЕРНАЯ РАКЕТА", List.of(
                "§7Включается сирена воздушной тревоги,",
                "§7падает ядерная боеголовка и образуется",
                "§7гигантский ядерный гриб с радиацией!",
                "",
                "§cОсторожно: эпичный эффект!"
        )));

        inv.setItem(24, createItem(Material.RED_CONCRETE, "§c§l🏎 Бешеный Спорткар", List.of(
                "§7На огромной скорости вылетает спорткар",
                "§7и подбрасывает игрока в стратосферу!",
                "",
                "§eНажмите, чтобы запустить"
        )));

        inv.setItem(30, createItem(Material.ANVIL, "§4§l🔨 Анимация Бана", List.of(
                "§7Игрока поднимает в воздух,",
                "§7бьют молнии и происходит кик/бан!",
                "",
                "§eНажмите, чтобы наказать"
        )));

        inv.setItem(32, createItem(Material.LEATHER_BOOTS, "§e§l👢 Анимация Кика (Пинок)", List.of(
                "§7Гигантский пинок отправляет игрока",
                "§7в полёт и кикает с сервера!",
                "",
                "§eНажмите, чтобы кикнуть"
        )));

        inv.setItem(40, createItem(Material.ARROW, "§b« Вернуться к выбору игрока", List.of()));

        admin.openInventory(inv);
    }

    private static ItemStack createItem(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
}
