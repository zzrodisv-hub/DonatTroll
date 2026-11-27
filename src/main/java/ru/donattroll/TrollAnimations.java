package ru.donattroll;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class TrollAnimations {

    public static void startControllableShahed(DonatTrollPlugin plugin, Player pilot, Player target) {
        Location startLoc = pilot.getLocation().add(0, 2, 0);
        World world = startLoc.getWorld();

        ArmorStand seat = world.spawn(startLoc, ArmorStand.class, as -> {
            as.setInvisible(true);
            as.setGravity(false);
            as.setInvulnerable(true);
            as.setMarker(false);
        });

        List<BlockDisplay> parts = new ArrayList<>();
        parts.add(spawnPart(world, startLoc, Material.GRAY_CONCRETE, -0.5f, 0.2f, -1.0f, 1.0f, 0.2f, 2.2f));
        parts.add(spawnPart(world, startLoc, Material.LIGHT_GRAY_CONCRETE, -1.3f, 0.2f, -0.8f, 2.6f, 0.15f, 1.0f));
        parts.add(spawnPart(world, startLoc, Material.TNT, -0.25f, 0.1f, 0.8f, 0.5f, 0.4f, 0.6f));

        seat.addPassenger(pilot);
        pilot.sendTitle("§c§lВЫ ЗА РУЛЁМ ШАХЕДА!", "§7Наводите мышку на §e" + target.getName() + "§7! Shift — выход", 5, 60, 10);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks++;
                if (!seat.getPassengers().contains(pilot) || !pilot.isOnline() || ticks > 600) {
                    explodeShahed(seat.getLocation(), parts, seat);
                    cancel();
                    return;
                }

                if (ticks % 3 == 0) {
                    world.playSound(seat.getLocation(), Sound.ENTITY_BEE_LOOP, 2.0f, 0.6f);
                }

                Vector dir = pilot.getLocation().getDirection().normalize().multiply(0.85);
                Location next = seat.getLocation().add(dir);
                next.setYaw(pilot.getLocation().getYaw());
                next.setPitch(pilot.getLocation().getPitch());

                seat.teleport(next);
                for (BlockDisplay bd : parts) {
                    bd.teleport(next);
                }

                world.spawnParticle(Particle.SMOKE, next, 3, 0.1, 0.1, 0.1, 0.01);

                boolean hitBlock = !next.getBlock().isPassable();
                boolean hitTarget = target.isOnline() && target.getWorld().equals(world)
                        && next.distance(target.getLocation()) < 2.8;

                if (hitBlock || hitTarget) {
                    if (hitTarget) {
                        target.sendTitle("§4§lПРИЛЁТ!", "§cВас атаковал дрон-камикадзе!", 5, 40, 10);
                        target.setVelocity(new Vector(0, 1.8, 0));
                    }
                    explodeShahed(next, parts, seat);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private static void explodeShahed(Location loc, List<BlockDisplay> parts, ArmorStand seat) {
        parts.forEach(Entity::remove);
        seat.remove();
        World w = loc.getWorld();
        w.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 3);
        w.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.7f);
        w.createExplosion(loc, 3.0f, false, false);
    }

    public static void startBusAnimation(DonatTrollPlugin plugin, Player target, boolean isTck) {
        World world = target.getWorld();
        Location tLoc = target.getLocation();
        Vector forward = tLoc.getDirection().setY(0).normalize();
        if (forward.lengthSquared() == 0) forward = new Vector(1, 0, 0);

        Location spawnLoc = tLoc.clone().subtract(forward.clone().multiply(14));
        spawnLoc.setY(tLoc.getY());

        Material bodyMat = isTck ? Material.GREEN_CONCRETE : Material.WHITE_CONCRETE;
        Material stripeMat = isTck ? Material.LIME_CONCRETE : Material.RED_CONCRETE;

        List<BlockDisplay> bus = new ArrayList<>();
        bus.add(spawnPart(world, spawnLoc, bodyMat, -1.2f, 0.4f, -2.2f, 2.4f, 1.8f, 4.4f));
        bus.add(spawnPart(world, spawnLoc, stripeMat, -1.25f, 1.1f, -2.0f, 2.5f, 0.4f, 4.0f));
        bus.add(spawnPart(world, spawnLoc, Material.BLACK_STAINED_GLASS, -1.1f, 1.3f, 2.15f, 2.2f, 0.7f, 0.15f));
        bus.add(spawnPart(world, spawnLoc, Material.BLACK_CONCRETE, -1.3f, 0.0f, 1.2f, 2.6f, 0.6f, 0.6f));
        bus.add(spawnPart(world, spawnLoc, Material.BLACK_CONCRETE, -1.3f, 0.0f, -1.5f, 2.6f, 0.6f, 0.6f));

        Vector finalDir = forward.clone();

        new BukkitRunnable() {
            int tick = 0;
            boolean captured = false;

            @Override
            public void run() {
                tick++;
                if (!target.isOnline()) {
                    bus.forEach(Entity::remove);
                    cancel();
                    return;
                }

                if (tick % 6 == 0) {
                    if (isTck) {
                        world.playSound(bus.get(0).getLocation(), Sound.ENTITY_MINECART_RIDING, 2.0f, 0.5f);
                    } else {
                        float pitch = (tick % 12 == 0) ? 1.5f : 1.0f;
                        world.playSound(bus.get(0).getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 2.5f, pitch);
                    }
                }

                Location current = bus.get(0).getLocation();

                if (!captured) {
                    Vector toTarget = target.getLocation().toVector().subtract(current.toVector()).setY(0);
                    if (toTarget.length() > 1.8) {
                        Vector step = toTarget.normalize().multiply(0.65);
                        Location next = current.add(step);
                        next.setY(target.getLocation().getY());
                        bus.forEach(bd -> bd.teleport(next));
                        world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, next, 2, 0.3, 0.1, 0.3, 0.01);
                    } else {
                        captured = true;
                        if (isTck) {
                            target.sendTitle("§2§lВАС ПОЙМАЛ БУСИК ТЦК!", "§aДобро пожаловать на борт!", 5, 60, 10);
                        } else {
                            target.sendTitle("§f§lСАНИТАРЫ ПРИЕХАЛИ!", "§cВас везут в психбольницу...", 5, 60, 10);
                            target.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 200, 2));
                            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 1));
                        }
                        world.playSound(current, Sound.BLOCK_IRON_DOOR_CLOSE, 2.0f, 0.8f);
                    }
                } else {
                    Vector flyAway = finalDir.clone().multiply(0.7).setY(0.35);
                    Location next = current.add(flyAway);
                    bus.forEach(bd -> bd.teleport(next));
                    target.teleport(next.clone().add(0, 0.8, 0));
                    world.spawnParticle(Particle.CLOUD, next, 5, 0.5, 0.2, 0.5, 0.02);

                    if (tick > 95) {
                        bus.forEach(Entity::remove);
                        if (isTck) {
                            String cmd = plugin.getConfig().getString("settings.tck-command", "kick %player% Вас забрал бусик ТЦК!")
                                    .replace("%player%", target.getName());
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                        }
                        cancel();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public static void startHelicopter(DonatTrollPlugin plugin, Player target) {
        World world = target.getWorld();
        Location start = target.getLocation().add(0, 12, 0);

        List<BlockDisplay> heli = new ArrayList<>();
        heli.add(spawnPart(world, start, Material.GREEN_TERRACOTTA, -1.0f, 0.0f, -2.0f, 2.0f, 1.4f, 4.0f));
        heli.add(spawnPart(world, start, Material.LIGHT_BLUE_STAINED_GLASS, -0.9f, 0.2f, 1.8f, 1.8f, 1.0f, 1.0f));
        heli.add(spawnPart(world, start, Material.GRAY_CONCRETE, -0.3f, 0.5f, -4.5f, 0.6f, 0.6f, 2.5f));
        BlockDisplay rotor = spawnPart(world, start, Material.IRON_BLOCK, -3.5f, 1.5f, -0.3f, 7.0f, 0.15f, 0.6f);
        heli.add(rotor);

        target.sendTitle("§c§lВЕРТОЛЁТ НАД ВАМИ!", "§7Срочно в укрытие!", 5, 50, 10);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks++;
                if (!target.isOnline() || ticks > 140) {
                    heli.forEach(Entity::remove);
                    cancel();
                    return;
                }

                Location hover = target.getLocation().add(Math.sin(ticks * 0.08) * 3, 11, Math.cos(ticks * 0.08) * 3);
                for (BlockDisplay bd : heli) {
                    bd.teleport(hover);
                }

                Transformation tr = rotor.getTransformation();
                tr.getLeftRotation().set(new AxisAngle4f(ticks * 0.8f, 0, 1, 0));
                rotor.setTransformation(tr);

                if (ticks % 4 == 0) {
                    world.playSound(hover, Sound.ENTITY_ENDER_DRAGON_FLAP, 2.0f, 1.8f);
                }

                if (ticks % 15 == 0) {
                    Fireball fb = world.spawn(hover.clone().subtract(0, 1, 0), Fireball.class);
                    Vector aim = target.getLocation().toVector().subtract(hover.toVector()).normalize().multiply(1.4);
                    fb.setDirection(aim);
                    fb.setYield(1.5f);
                    fb.setIsIncendiary(false);
                    world.playSound(hover, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 2.5f, 0.7f);
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public static void startRocket(DonatTrollPlugin plugin, Player target, boolean nuclear) {
        World world = target.getWorld();
        Location impactLoc = target.getLocation().clone();
        Location skyLoc = impactLoc.clone().add(0, 45, 0);

        if (nuclear) {
            target.sendTitle("§4§l☢ ЯДЕРНАЯ ТРЕВОГА! ☢", "§cУдар через 3 секунды...", 5, 60, 10);
            world.playSound(impactLoc, Sound.ENTITY_WITHER_SPAWN, 3.0f, 0.5f);
        }

        List<BlockDisplay> rocket = new ArrayList<>();
        float scale = nuclear ? 2.2f : 1.0f;
        rocket.add(spawnPart(world, skyLoc, nuclear ? Material.YELLOW_CONCRETE : Material.WHITE_CONCRETE,
                -0.5f * scale, 0f, -0.5f * scale, 1.0f * scale, 4.0f * scale, 1.0f * scale));
        rocket.add(spawnPart(world, skyLoc, Material.RED_CONCRETE,
                -0.4f * scale, -1.0f * scale, -0.4f * scale, 0.8f * scale, 1.0f * scale, 0.8f * scale));

        new BukkitRunnable() {
            double y = 45;

            @Override
            public void run() {
                y -= nuclear ? 1.1 : 1.5;
                Location current = impactLoc.clone().add(0, y, 0);
                rocket.forEach(bd -> bd.teleport(current));

                world.spawnParticle(Particle.FLAME, current.clone().add(0, 4 * scale, 0), 15, 0.3, 0.5, 0.3, 0.05);
                world.spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, current.clone().add(0, 5 * scale, 0), 10, 0.4, 0.5, 0.4, 0.02);

                if (y <= 0) {
                    rocket.forEach(Entity::remove);
                    if (nuclear) {
                        triggerNukeMushroom(plugin, impactLoc, target);
                    } else {
                        world.spawnParticle(Particle.EXPLOSION_EMITTER, impactLoc, 5);
                        world.playSound(impactLoc, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.6f);
                        world.createExplosion(impactLoc, 4.0f, false, false);
                        target.setVelocity(new Vector(0, 2.2, 0));
                    }
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private static void triggerNukeMushroom(DonatTrollPlugin plugin, Location center, Player target) {
        World world = center.getWorld();
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 5.0f, 0.3f);
        world.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 5.0f, 0.5f);
        world.createExplosion(center, 6.0f, false, false);

        if (target.isOnline()) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 80, 1));
            target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 120, 1));
            target.setVelocity(new Vector(0, 3.0, 0));
        }

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                step++;
                if (step > 40) {
                    cancel();
                    return;
                }
                for (double h = 0; h < 18; h += 1.5) {
                    world.spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, center.clone().add(0, h, 0), 8, 1.5, 0.5, 1.5, 0.01);
                    world.spawnParticle(Particle.FLAME, center.clone().add(0, h, 0), 4, 1.0, 0.5, 1.0, 0.02);
                }
                for (int i = 0; i < 360; i += 20) {
                    double rad = Math.toRadians(i);
                    double radius = 6.0 + (step * 0.15);
                    double x = Math.cos(rad) * radius;
                    double z = Math.sin(rad) * radius;
                    Location capLoc = center.clone().add(x, 18, z);
                    world.spawnParticle(Particle.EXPLOSION, capLoc, 1);
                    world.spawnParticle(Particle.CAMPFIRE_SIGNAL_SMOKE, capLoc, 4, 1.0, 1.0, 1.0, 0.01);
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    public static void startSportCar(DonatTrollPlugin plugin, Player target) {
        World world = target.getWorld();
        Location tLoc = target.getLocation();
        Vector dir = tLoc.getDirection().setY(0).normalize();
        if (dir.lengthSquared() == 0) dir = new Vector(1, 0, 0);

        Location start = tLoc.clone().subtract(dir.clone().multiply(18));
        List<BlockDisplay> car = new ArrayList<>();
        car.add(spawnPart(world, start, Material.RED_CONCRETE, -1.0f, 0.3f, -2.0f, 2.0f, 0.8f, 4.0f));
        car.add(spawnPart(world, start, Material.BLACK_STAINED_GLASS, -0.8f, 1.0f, -0.8f, 1.6f, 0.6f, 1.8f));
        car.add(spawnPart(world, start, Material.GOLD_BLOCK, -1.0f, 1.1f, -2.1f, 2.0f, 0.2f, 0.3f));

        Vector driveDir = dir.clone();

        new BukkitRunnable() {
            int ticks = 0;
            boolean hit = false;

            @Override
            public void run() {
                ticks++;
                Location next = car.get(0).getLocation().add(driveDir.clone().multiply(1.35));
                car.forEach(bd -> bd.teleport(next));
                world.spawnParticle(Particle.FLAME, next, 4, 0.3, 0.1, 0.3, 0.02);

                if (!hit && target.isOnline() && next.distance(target.getLocation()) < 2.5) {
                    hit = true;
                    world.playSound(next, Sound.ENTITY_IRON_GOLEM_HURT, 3.0f, 0.5f);
                    target.setVelocity(driveDir.clone().multiply(2.5).setY(2.2));
                    target.sendTitle("§c§lБИП-БИП!", "§eВас сбил спорткар!", 5, 40, 10);
                }

                if (ticks > 35) {
                    car.forEach(Entity::remove);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    public static void startBanAnimation(DonatTrollPlugin plugin, Player target) {
        World world = target.getWorld();
        target.sendTitle("§4§lВЫ ПРИГОВОРЕНЫ К БАНУ!", "§cПриготовьтесь...", 5, 70, 10);
        target.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 80, 2));

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                step++;
                if (!target.isOnline()) {
                    cancel();
                    return;
                }

                Location loc = target.getLocation();
                for (int i = 0; i < 360; i += 30) {
                    double rad = Math.toRadians(i + step * 15);
                    Location pLoc = loc.clone().add(Math.cos(rad) * 1.5, 1.0, Math.sin(rad) * 1.5);
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, pLoc, 1, 0, 0, 0, 0);
                }

                if (step == 2 || step == 4) {
                    world.strikeLightningEffect(loc);
                }

                if (step >= 6) {
                    world.strikeLightningEffect(loc);
                    world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 2);

                    boolean realBan = plugin.getConfig().getBoolean("settings.real-ban-on-ban-anim", false);
                    String cmd = realBan
                            ? plugin.getConfig().getString("settings.ban-command", "ban %player% Наказан!")
                            : plugin.getConfig().getString("settings.kick-command", "kick %player% &4&lBAN-ANIMATION!");

                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", target.getName()));
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 10L, 12L);
    }

    public static void startKickAnimation(DonatTrollPlugin plugin, Player target) {
        World world = target.getWorld();
        Location loc = target.getLocation();
        Vector kickDir = loc.getDirection().multiply(-1).setY(1.8).normalize().multiply(3.5);

        world.playSound(loc, Sound.ENTITY_PLAYER_ATTACK_CRIT, 3.0f, 0.5f);
        world.spawnParticle(Particle.EXPLOSION, loc, 3);
        target.setVelocity(kickDir);
        target.sendTitle("§e§lПИНОК ПОД ЗАД!", "§7Счастливого полёта!", 5, 40, 10);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.isOnline()) {
                    String cmd = plugin.getConfig().getString("settings.kick-command", "kick %player% &eВас кикнули!")
                            .replace("%player%", target.getName());
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
                }
            }
        }.runTaskLater(plugin, 25L);
    }

    private static BlockDisplay spawnPart(World world, Location loc, Material mat,
                                          float tx, float ty, float tz, float sx, float sy, float sz) {
        return world.spawn(loc, BlockDisplay.class, bd -> {
            bd.setBlock(mat.createBlockData());
            bd.setTeleportDuration(2);
            Transformation tr = bd.getTransformation();
            tr.getTranslation().set(new Vector3f(tx, ty, tz));
            tr.getScale().set(new Vector3f(sx, sy, sz));
            bd.setTransformation(tr);
        });
    }
}
