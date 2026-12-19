package ru.xuipenic.minevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;

/** Lightweight client-only cosmetic effects. */
public final class VisualOverhaul {
    private static int tick;
    private static long sessionTicks;
    private static int previousHurtTime;
    private static int damageFlash;
    private static int pickupFlash;
    private static boolean wasOnGround = true;
    private static boolean wasTouchingWater;
    private static boolean wasFallFlying;
    private static int lowHealthPulse;
    private static final Map<Integer, Integer> previousCounts = new HashMap<>();

    private VisualOverhaul() {}

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            previousCounts.clear();
            previousHurtTime = 0;
            return;
        }
        tick++;
        sessionTicks++;
        var player = client.player;

        // Independent cosmetic particle styles.
        if (tick % 5 == 0) {
            double angle = tick * 0.17;
            double radius = 0.72;
            double px = player.getX() + Math.cos(angle) * radius;
            double pz = player.getZ() + Math.sin(angle) * radius;
            double py = player.getY() + 0.45 + Math.sin(angle * 1.7) * 0.25;
            if (VisualSettings.isEnabled("aura_crystal", false))
                client.world.addParticle(ParticleTypes.END_ROD, false, false, px, py, pz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("aura_soul", false))
                client.world.addParticle(ParticleTypes.SOUL, false, false, px, py, pz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("aura_flame", false))
                client.world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, false, false, px, py, pz, 0, 0.015, 0);
            if (VisualSettings.isEnabled("aura_hearts", false) && tick % 15 == 0)
                client.world.addParticle(ParticleTypes.HEART, false, false, px, py, pz, 0, 0.02, 0);
            if (VisualSettings.isEnabled("aura_enchant", false))
                client.world.addParticle(ParticleTypes.ENCHANT, false, false, px, py, pz, 0, 0.08, 0);
        }

        boolean moving = Math.hypot(player.getVelocity().x, player.getVelocity().z) > 0.045;
        if (moving && tick % 4 == 0) {
            double tx = player.getX() - player.getVelocity().x * 1.8;
            double tz = player.getZ() - player.getVelocity().z * 1.8;
            if (VisualSettings.isEnabled("trail_crystal", false))
                client.world.addParticle(ParticleTypes.END_ROD, false, false, tx, player.getY() + 0.12, tz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("trail_soul", false))
                client.world.addParticle(ParticleTypes.SOUL, false, false, tx, player.getY() + 0.12, tz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("trail_flame", false) && player.isSprinting())
                client.world.addParticle(ParticleTypes.FLAME, false, false, tx, player.getY() + 0.12, tz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("trail_enchant", false))
                client.world.addParticle(ParticleTypes.ENCHANT, false, false, tx, player.getY() + 0.12, tz, 0, 0.07, 0);
        }

        if (VisualSettings.isEnabled("jump_effect", false) && wasOnGround && !player.isOnGround() && player.getVelocity().y > 0.05) {
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2.0 * i / 12.0;
                client.world.addParticle(ParticleTypes.END_ROD, false, false, player.getX(), player.getY() + 0.08, player.getZ(),
                        Math.cos(a) * 0.12, 0.06, Math.sin(a) * 0.12);
            }
        }
        if (VisualSettings.isEnabled("landing_effect", false) && !wasOnGround && player.isOnGround()) {
            for (int i = 0; i < 20; i++) {
                double a = Math.PI * 2.0 * i / 20.0;
                client.world.addParticle(ParticleTypes.CLOUD, false, false, player.getX(), player.getY() + 0.05, player.getZ(),
                        Math.cos(a) * 0.16, 0.015, Math.sin(a) * 0.16);
            }
        }

        boolean touchingWater = player.isTouchingWater();
        if (VisualSettings.isEnabled("water_entry_splash", false) && touchingWater && !wasTouchingWater) {
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2.0 * i / 14.0;
                client.world.addParticle(ParticleTypes.SPLASH, false, false, player.getX(), player.getY() + 0.12, player.getZ(),
                        Math.cos(a) * 0.12, 0.04, Math.sin(a) * 0.12);
            }
        }
        if (VisualSettings.isEnabled("water_exit_splash", false) && !touchingWater && wasTouchingWater) {
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * 2.0 * i / 10.0;
                client.world.addParticle(ParticleTypes.SPLASH, false, false, player.getX(), player.getY() + 0.05, player.getZ(),
                        Math.cos(a) * 0.08, 0.035, Math.sin(a) * 0.08);
            }
        }
        wasTouchingWater = touchingWater;

        if (VisualSettings.isEnabled("elytra_trail", false) && player.isGliding() && tick % 2 == 0) {
            client.world.addParticle(ParticleTypes.FIREWORK, false, false,
                    player.getX() - player.getVelocity().x * 1.5,
                    player.getY() - player.getVelocity().y * 0.4,
                    player.getZ() - player.getVelocity().z * 1.5,
                    0, 0.015, 0);
        }
        if (VisualSettings.isEnabled("night_fireflies", false)
                && client.world.getTimeOfDay() % 24000L > 13000L
                && client.world.getTimeOfDay() % 24000L < 23000L && tick % 12 == 0) {
            double a = Math.random() * Math.PI * 2.0;
            double r = 2.0 + Math.random() * 2.0;
            client.world.addParticle(ParticleTypes.GLOW, false, false,
                    player.getX() + Math.cos(a) * r,
                    player.getY() + 0.5 + Math.random() * 1.2,
                    player.getZ() + Math.sin(a) * r, 0, 0.008, 0);
        }
        if (VisualSettings.isEnabled("potion_aura", false)
                && !player.getStatusEffects().isEmpty() && tick % 7 == 0) {
            double a = tick * 0.31;
            client.world.addParticle(ParticleTypes.WITCH, false, false,
                    player.getX() + Math.cos(a) * 0.7, player.getY() + 0.65,
                    player.getZ() + Math.sin(a) * 0.7, 0, 0.025, 0);
        }
        if (VisualSettings.isEnabled("rain_mist", false) && client.world.isRaining()
                && tick % 8 == 0 && client.world.isSkyVisible(player.getBlockPos().up())) {
            double a = Math.random() * Math.PI * 2.0;
            double r = 1.0 + Math.random() * 1.5;
            client.world.addParticle(ParticleTypes.FALLING_WATER, false, false,
                    player.getX() + Math.cos(a) * r, player.getY() + 2.0,
                    player.getZ() + Math.sin(a) * r, 0, -0.08, 0);
        }
        if (VisualSettings.isEnabled("lava_sparks", false) && player.isInLava() && tick % 5 == 0) {
            client.world.addParticle(ParticleTypes.DRIPPING_LAVA, false, false,
                    player.getX() + (Math.random() - 0.5) * 0.8,
                    player.getY() + 0.6,
                    player.getZ() + (Math.random() - 0.5) * 0.8, 0, 0, 0);
        }
        if (VisualSettings.isEnabled("walking_sparkles", false) && moving
                && player.isOnGround() && tick % 9 == 0) {
            client.world.addParticle(ParticleTypes.HAPPY_VILLAGER, false, false,
                    player.getX() + (Math.random() - 0.5) * 0.5,
                    player.getY() + 0.08,
                    player.getZ() + (Math.random() - 0.5) * 0.5, 0, 0.015, 0);
        }


        if (moving && player.isOnGround() && tick % 6 == 0) {
            double fx = player.getX() + (Math.random() - 0.5) * 0.45;
            double fz = player.getZ() + (Math.random() - 0.5) * 0.45;
            if (VisualSettings.isEnabled("crystal_footsteps", false)) client.world.addParticle(ParticleTypes.END_ROD, false, false, fx, player.getY()+0.08, fz, 0, 0.02, 0);
            if (VisualSettings.isEnabled("soul_footsteps", false)) client.world.addParticle(ParticleTypes.SOUL, false, false, fx, player.getY()+0.08, fz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("heart_footsteps", false)) client.world.addParticle(ParticleTypes.HEART, false, false, fx, player.getY()+0.12, fz, 0, 0.025, 0);
            if (VisualSettings.isEnabled("cloud_footsteps", false)) client.world.addParticle(ParticleTypes.CLOUD, false, false, fx, player.getY()+0.05, fz, 0, 0.01, 0);
            if (VisualSettings.isEnabled("magic_footsteps", false)) client.world.addParticle(ParticleTypes.ENCHANT, false, false, fx, player.getY()+0.12, fz, 0, 0.05, 0);
        }
        if (VisualSettings.isEnabled("sprint_crit", false) && moving && player.isSprinting() && tick % 4 == 0)
            client.world.addParticle(ParticleTypes.CRIT, false, false, player.getX()-player.getVelocity().x, player.getY()+0.2, player.getZ()-player.getVelocity().z, 0, 0.025, 0);
        if (VisualSettings.isEnabled("swim_bubbles", false) && player.isSwimming() && tick % 3 == 0)
            client.world.addParticle(ParticleTypes.BUBBLE, false, false, player.getX(), player.getY()+0.35, player.getZ(), 0, 0.06, 0);
        if (VisualSettings.isEnabled("water_surface_sparkles", false) && player.isTouchingWater() && tick % 8 == 0)
            client.world.addParticle(ParticleTypes.SPLASH, false, false, player.getX()+(Math.random()-0.5), player.getY()+0.75, player.getZ()+(Math.random()-0.5), 0, 0.015, 0);
        if (VisualSettings.isEnabled("night_glow_ring", false) && client.world.getTimeOfDay()%24000L > 13000L && client.world.getTimeOfDay()%24000L < 23000L && tick%7==0) {
            double a=tick*0.22;
            client.world.addParticle(ParticleTypes.GLOW, false, false, player.getX()+Math.cos(a)*0.85, player.getY()+0.5+Math.sin(a*1.3)*0.25, player.getZ()+Math.sin(a)*0.85, 0, 0.015, 0);
        }
        if (VisualSettings.isEnabled("landing_hearts", false) && !wasOnGround && player.isOnGround() && tick%2==0)
            for(int i=0;i<6;i++) client.world.addParticle(ParticleTypes.HEART, false, false, player.getX()+(Math.random()-0.5)*0.8, player.getY()+0.15, player.getZ()+(Math.random()-0.5)*0.8, 0, 0.04, 0);

        wasOnGround = player.isOnGround();

        if (VisualSettings.isEnabled("water_bubbles", false) && player.isSubmergedInWater() && tick % 3 == 0) {
            client.world.addParticle(ParticleTypes.BUBBLE, false, false, player.getX(), player.getY() + 0.4, player.getZ(),
                    (Math.random() - 0.5) * 0.04, 0.06, (Math.random() - 0.5) * 0.04);
        }
        if (VisualSettings.isEnabled("sprint_sparks", false) && player.isSprinting() && moving && tick % 3 == 0) {
            client.world.addParticle(ParticleTypes.ELECTRIC_SPARK, false, false,
                    player.getX() - player.getVelocity().x, player.getY() + 0.15,
                    player.getZ() - player.getVelocity().z, 0, 0.015, 0);
        }

        if (player.getHealth() <= 6.0F && VisualSettings.isEnabled("low_health_pulse", false))
            lowHealthPulse = (lowHealthPulse + 1) % 40;
        else lowHealthPulse = 0;

        if (VisualSettings.isEnabled("ambient_aura", false) && tick % 4 == 0) {
            double angle = tick * 0.19;
            double radius = 0.62;
            client.world.addParticle(ParticleTypes.END_ROD, false, false,
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + 0.35 + (tick % 12) * 0.07,
                    player.getZ() + Math.sin(angle) * radius,
                    0, 0.015, 0);
        }

        if (VisualSettings.isEnabled("footstep_trail", false)
                && player.isOnGround() && player.isSprinting()
                && Math.hypot(player.getVelocity().x, player.getVelocity().z) > 0.04 && tick % 5 == 0) {
            client.world.addParticle(ParticleTypes.CLOUD, false, false,
                    player.getX(), player.getY() + 0.08, player.getZ(),
                    0, 0.015, 0);
        }

        if (player.hurtTime > previousHurtTime && player.hurtTime > 0
                && VisualSettings.isEnabled("damage_flash", false)) {
            damageFlash = 7;
        }
        if (player.hurtTime > previousHurtTime && player.hurtTime > 0 && VisualSettings.isEnabled("damage_stars", false)) {
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 2.0 * i / 8.0;
                client.world.addParticle(ParticleTypes.CRIT, false, false, player.getX(), player.getY() + 0.9, player.getZ(), Math.cos(a) * 0.12, 0.08, Math.sin(a) * 0.12);
            }
        }
        previousHurtTime = player.hurtTime;
        if (damageFlash > 0) damageFlash--;

        if (VisualSettings.isEnabled("pickup_sparkles", false)) {
            int changed = 0;
            for (int i = 0; i < player.getInventory().size(); i++) {
                int count = player.getInventory().getStack(i).getCount();
                Integer old = previousCounts.put(i, count);
                if (old != null && count > old) changed++;
            }
            if (changed > 0) pickupFlash = 8;
        } else {
            previousCounts.clear();
        }
        if (pickupFlash > 0) pickupFlash--;
    }

    private static java.util.List<net.minecraft.item.ItemStack> armorStacks(MinecraftClient client) {
        java.util.List<net.minecraft.item.ItemStack> items = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) items.add(client.player.getInventory().getStack(36 + i));
        return items;
    }

    private static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x, y, x + w, y + 1, color);
        ctx.fill(x, y + h - 1, x + w, y + h, color);
        ctx.fill(x, y, x + 1, y + h, color);
        ctx.fill(x + w - 1, y, x + w, y + h, color);
    }

    public static void renderHud(MinecraftClient client, DrawContext ctx) {
        if (client.player == null) return;
        if (VisualSettings.isEnabled("armor_indicator", false)) {
            String armor = "БРОНЯ  " + client.player.getArmor() + "/20";
            int x = client.getWindow().getScaledWidth() / 2 + 104;
            int y = client.getWindow().getScaledHeight() - 38;
            ctx.fill(x - 4, y - 3, x + client.textRenderer.getWidth(armor) + 4, y + 11, 0xB8101713);
            ctx.drawText(client.textRenderer, armor, x, y, 0xFFE1F5E9, true);
        }
        if (VisualSettings.isEnabled("hotbar_highlight", false)) {
            int selected = client.player.getInventory().getSelectedSlot();
            int x = client.getWindow().getScaledWidth() / 2 - 91 + selected * 20;
            int y = client.getWindow().getScaledHeight() - 23;
            drawBorder(ctx,x, y, 22, 22, 0xFF63E6A5);
        }
        if (VisualSettings.isEnabled("custom_health_bar", false)) {
            int x = client.getWindow().getScaledWidth() / 2 - 91;
            int y = client.getWindow().getScaledHeight() - 49;
            float max = Math.max(1.0F, client.player.getMaxHealth());
            float health = MathHelper.clamp(client.player.getHealth() / max, 0.0F, 1.0F);
            ctx.fill(x, y, x + 182, y + 5, 0xCC101A14);
            ctx.fill(x, y, x + Math.round(182 * health), y + 5, 0xFF55E69A);
            drawBorder(ctx,x, y, 182, 5, 0xFFB8FFD5);
        }
        if (damageFlash > 0 && VisualSettings.isEnabled("damage_flash", false)) {
            int alpha = Math.min(75, damageFlash * 9);
            ctx.fill(0, 0, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight(),
                    (alpha << 24) | 0x00D94B4B);
        }
        if (pickupFlash > 0 && VisualSettings.isEnabled("pickup_sparkles", false)) {
            int x = client.getWindow().getScaledWidth() / 2 + 96;
            int y = client.getWindow().getScaledHeight() - 48;
            ctx.drawText(client.textRenderer, "✦", x, y, 0xFFFFD76A, true);
        }

        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();
        if (lowHealthPulse > 0 && VisualSettings.isEnabled("low_health_pulse", false)) {
            int alpha = 16 + (int)(Math.sin(lowHealthPulse * Math.PI / 20.0) * 22);
            int color = (alpha << 24) | 0x00D92F3F;
            ctx.fill(0, 0, sw, 5, color);
            ctx.fill(0, sh - 5, sw, sh, color);
            ctx.fill(0, 0, 5, sh, color);
            ctx.fill(sw - 5, 0, sw, sh, color);
        }
        if (VisualSettings.isEnabled("custom_crosshair", false) && client.options.getPerspective().isFirstPerson()) {
            int cx = sw / 2, cy = sh / 2;
            ctx.fill(cx - 7, cy, cx - 3, cy + 1, 0xFF63E6A5);
            ctx.fill(cx + 4, cy, cx + 8, cy + 1, 0xFF63E6A5);
            ctx.fill(cx, cy - 7, cx + 1, cy - 3, 0xFF63E6A5);
            ctx.fill(cx, cy + 4, cx + 1, cy + 8, 0xFF63E6A5);
            drawBorder(ctx,cx - 1, cy - 1, 3, 3, 0xFFDAFFE9);
        }
        if (VisualSettings.isEnabled("center_dot", false) && client.options.getPerspective().isFirstPerson()) {
            int cx = sw / 2, cy = sh / 2;
            ctx.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
        }
        if (VisualSettings.isEnabled("world_time_panel", false)) {
            long t = Math.floorMod(client.world.getTimeOfDay(), 24000L);
            String time = String.format(java.util.Locale.ROOT, "%02d:%02d", (t / 1000 + 6) % 24, (t % 1000) * 60 / 1000);
            drawPanel(ctx, client, "МИР  " + time, 8, sh - 30);
        }
        if (VisualSettings.isEnabled("biome_panel", false)) {
            String biome = client.world.getBiome(client.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath().replace('_', ' ')).orElse("unknown");
            drawPanel(ctx, client, "БИОМ  " + biome, 8, sh - 48);
        }
        if (VisualSettings.isEnabled("speedometer", false)) {
            double speed = Math.hypot(client.player.getVelocity().x, client.player.getVelocity().z) * 20.0;
            drawPanel(ctx, client, String.format(java.util.Locale.ROOT, "СКОРОСТЬ  %.2f м/с", speed), sw - 150, 8);
        }


        if (VisualSettings.isEnabled("world_info_panel", false)) {
            String dimension = client.world.getRegistryKey().getValue().getPath();
            String biome = client.world.getBiome(client.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath().replace('_', ' ')).orElse("unknown");
            drawPanel(ctx, client, dimension.toUpperCase(java.util.Locale.ROOT) + "  •  " + biome, 8, sh - 66);
        }
        if (VisualSettings.isEnabled("position_panel", false)) {
            drawPanel(ctx, client, String.format(java.util.Locale.ROOT, "ПОЗИЦИЯ  %.1f / %.1f / %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()), sw - 190, sh - 30);
        }
        if (VisualSettings.isEnabled("inventory_summary_panel", false)) {
            int used = 0;
            for (int i = 0; i < 36; i++) if (!client.player.getInventory().getStack(i).isEmpty()) used++;
            drawPanel(ctx, client, "ИНВЕНТАРЬ  " + used + "/36  •  СВОБОДНО " + (36 - used), sw - 190, sh - 48);
        }


        int rightY = 8;
        if (VisualSettings.isEnabled("durability_panel", false)) {
            var held = client.player.getMainHandStack();
            String durability = held.isDamageable() ? (held.getMaxDamage()-held.getDamage()) + " / " + held.getMaxDamage() : "НЕ ИЗНАШИВАЕТСЯ";
            drawPanel(ctx, client, "ПРОЧНОСТЬ  " + durability, sw - 190, rightY); rightY += 18;
        }
        if (VisualSettings.isEnabled("potion_effects_panel", false)) {
            var effects = client.player.getStatusEffects().stream().limit(4).toList();
            if (effects.isEmpty()) { drawPanel(ctx, client, "ЗЕЛЬЯ  НЕТ ЭФФЕКТОВ", sw - 190, rightY); rightY += 18; }
            else for (var effect : effects) {
                String name = effect.getEffectType().value().getName().getString();
                int seconds = effect.getDuration() / 20;
                drawPanel(ctx, client, name + "  " + seconds + "с", sw - 190, rightY); rightY += 18;
            }
        }
        if (VisualSettings.isEnabled("biome_temperature_panel", false)) {
            float temp = client.world.getBiome(client.player.getBlockPos()).value().getTemperature();
            drawPanel(ctx, client, String.format(java.util.Locale.ROOT, "ТЕМПЕРАТУРА  %.2f", temp), sw - 190, rightY); rightY += 18;
        }
        if (VisualSettings.isEnabled("movement_state_panel", false)) {
            var p = client.player;
            String state = p.isGliding() ? "ЭЛИТРЫ" : p.isSwimming() ? "ПЛАВАНИЕ" : p.isClimbing() ? "ЛАЗАНИЕ" : p.isSprinting() ? "БЕГ" : p.isSneaking() ? "КРАДЁТСЯ" : p.isOnGround() ? "ИДЁТ / СТОИТ" : "В ВОЗДУХЕ";
            drawPanel(ctx, client, "ДВИЖЕНИЕ  " + state, sw - 190, rightY); rightY += 18;
        }
        if (VisualSettings.isEnabled("session_timer_panel", false)) {
            long totalSeconds = sessionTicks / 20;
            String elapsed = String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", totalSeconds / 3600, (totalSeconds / 60) % 60, totalSeconds % 60);
            drawPanel(ctx, client, "СЕССИЯ  " + elapsed, sw - 190, rightY); rightY += 18;
        }
        if (VisualSettings.isEnabled("food_bar_custom", false)) {
            int food = client.player.getHungerManager().getFoodLevel();
            drawPanel(ctx, client, "ГОЛОД  " + "▰".repeat(Math.max(0, Math.min(20, food))) + "▱".repeat(20-Math.max(0, Math.min(20, food))), 8, sh - 84);
        }
        if (VisualSettings.isEnabled("xp_percent_bar", false)) {
            int pct = Math.max(0, Math.min(100, Math.round(client.player.experienceProgress * 100)));
            drawPanel(ctx, client, "ОПЫТ  " + "▰".repeat(pct / 5) + "▱".repeat(20 - pct / 5) + "  " + pct + "%", 8, sh - 102);
        }
        if (VisualSettings.isEnabled("day_progress_panel", false)) {
            long time = Math.floorMod(client.world.getTimeOfDay(), 24000L);
            int pct = (int)(time * 100 / 24000L);
            drawPanel(ctx, client, "ДЕНЬ  " + "▰".repeat(pct / 5) + "▱".repeat(20 - pct / 5) + "  " + pct + "%", 8, sh - 120);
        }

        int extraY = 8;

        if (VisualSettings.isEnabled("biome_name_panel", false)) { drawPanel(ctx, client, "БИОМ  " + client.world.getBiome(client.player.getBlockPos()).getKey().map(k->k.getValue().getPath()).orElse("unknown"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("block_underfoot_panel", false)) { drawPanel(ctx, client, "БЛОК  " + client.world.getBlockState(client.player.getBlockPos().down()).getBlock().getName().getString(), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("horizontal_speed_panel", false)) { drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"СКОРОСТЬ  %.2f",Math.hypot(client.player.getVelocity().x,client.player.getVelocity().z)*20), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("vertical_speed_panel", false)) { drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"ВЕРТИКАЛЬНО  %.2f",client.player.getVelocity().y*20), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("movement_state_panel", false)) { drawPanel(ctx, client, "ДВИЖЕНИЕ  " + (client.player.isGliding()?"ЭЛИТРЫ":client.player.isSwimming()?"ПЛАВАНИЕ":client.player.isSprinting()?"БЕГ":client.player.isSneaking()?"КРАДУСЬ":client.player.isOnGround()?"СТОЮ":"В ВОЗДУХЕ"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("sprint_state_panel", false)) { drawPanel(ctx, client, "БЕГ  " + (client.player.isSprinting()?"ДА":"НЕТ"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("sneak_state_panel", false)) { drawPanel(ctx, client, "ПРИСЕДАНИЕ  " + (client.player.isSneaking()?"ДА":"НЕТ"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("swimming_state_panel", false)) { drawPanel(ctx, client, "ПЛАВАНИЕ  " + (client.player.isSwimming()?"ДА":"НЕТ"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("flying_state_panel", false)) { drawPanel(ctx, client, "ЭЛИТРЫ  " + (client.player.isGliding()?"ДА":"НЕТ"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("session_timer_panel", false)) { long sec=sessionTicks/20; drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"СЕССИЯ  %02d:%02d:%02d",sec/3600,(sec/60)%60,sec%60), 8, extraY); extraY += 18; }

        if (VisualSettings.isEnabled("world_age_panel", false)) { drawPanel(ctx, client, "ВОЗРАСТ МИРА  " + (client.world.getTimeOfDay()/24000L+1), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("day_clock_panel", false)) { long t=Math.floorMod(client.world.getTimeOfDay(),24000L); drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"ЧАСЫ МИРА  %02d:%02d",(t/1000+6)%24,(t%1000)*60/1000), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("weather_status_panel", false)) { drawPanel(ctx, client, "ПОГОДА  " + (client.world.isThundering()?"ГРОЗА":client.world.isRaining()?"ДОЖДЬ":"ЯСНО"), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("dimension_panel", false)) { drawPanel(ctx, client, "ИЗМЕРЕНИЕ  " + client.world.getRegistryKey().getValue().getPath(), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("chunk_panel", false)) { drawPanel(ctx, client, "ЧАНК  " + (client.player.getBlockX()>>4) + " / " + (client.player.getBlockZ()>>4), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("facing_panel", false)) { drawPanel(ctx, client, "СТОРОНА  " + client.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("yaw_pitch_panel", false)) { drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"КАМЕРА  %.1f / %.1f",client.player.getYaw(),client.player.getPitch()), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("health_percent_panel", false)) { drawPanel(ctx, client, "ЗДОРОВЬЕ  " + Math.round(100*client.player.getHealth()/Math.max(1,client.player.getMaxHealth())) + "%", 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("absorption_panel", false)) { drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"ПОГЛОЩЕНИЕ  %.1f",client.player.getAbsorptionAmount()), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("air_supply_panel", false)) { drawPanel(ctx, client, "ВОЗДУХ  " + client.player.getAir() + " / " + client.player.getMaxAir(), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("food_percent_panel", false)) { drawPanel(ctx, client, "ГОЛОД  " + (client.player.getHungerManager().getFoodLevel()*5) + "%", 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("saturation_panel", false)) { drawPanel(ctx, client, String.format(java.util.Locale.ROOT,"НАСЫЩЕНИЕ  %.1f",client.player.getHungerManager().getSaturationLevel()), 8, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("armor_durability_panel", false)) { int n=0; for(var st:armorStacks(client)) if(st.isDamageable()) n+=st.getMaxDamage()-st.getDamage(); drawPanel(ctx, client, "ПРОЧНОСТЬ БРОНИ  " + n, sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("offhand_durability_panel", false)) { var st=client.player.getOffHandStack(); drawPanel(ctx, client, "ВТОРАЯ РУКА  " + (st.isDamageable()?(st.getMaxDamage()-st.getDamage())+"/"+st.getMaxDamage():"—"), sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("selected_slot_panel", false)) { drawPanel(ctx, client, "СЛОТ  " + (client.player.getInventory().getSelectedSlot()+1) + " / 9", sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("hotbar_items_panel", false)) { int n=0; for(int i=0;i<9;i++) n+=client.player.getInventory().getStack(i).getCount(); drawPanel(ctx, client, "ПРЕДМЕТОВ ХОТБАРА  " + n, sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("effects_count_panel", false)) { drawPanel(ctx, client, "ЭФФЕКТЫ  " + client.player.getStatusEffects().size(), sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("fire_status_panel", false)) { drawPanel(ctx, client, "ГОРЕНИЕ  " + (client.player.isOnFire()?"ДА":"НЕТ"), sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("water_status_panel", false)) { drawPanel(ctx, client, "В ВОДЕ  " + (client.player.isTouchingWater()?"ДА":"НЕТ"), sw-190, extraY); extraY += 18; }
        if (VisualSettings.isEnabled("target_position_panel", false)) { drawPanel(ctx, client, "ПОД НОГАМИ  " + client.player.getBlockPos().down().toShortString(), sw-190, extraY); extraY += 18; }

        int leftY = 8;
        if (VisualSettings.isEnabled("ping_panel", false)) {
            var network = client.getNetworkHandler();
            var entry = network == null ? null : network.getPlayerListEntry(client.player.getUuid());
            drawPanel(ctx, client, "ПИНГ  " + (entry == null ? "—" : entry.getLatency() + " мс"), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("direction_compass", false)) {
            drawPanel(ctx, client, "НАПРАВЛЕНИЕ  " + client.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("coords_panel", false)) {
            drawPanel(ctx, client, "XYZ  " + client.player.getBlockX() + " / " + client.player.getBlockY() + " / " + client.player.getBlockZ(), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("health_text_panel", false)) {
            drawPanel(ctx, client, String.format(java.util.Locale.ROOT, "ЗДОРОВЬЕ  %.1f / %.1f", client.player.getHealth(), client.player.getMaxHealth()), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("hunger_text_panel", false)) {
            drawPanel(ctx, client, "ГОЛОД  " + client.player.getHungerManager().getFoodLevel() + " / 20", 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("xp_text_panel", false)) {
            drawPanel(ctx, client, "УРОВЕНЬ  " + client.player.experienceLevel + "  •  " + Math.round(client.player.experienceProgress * 100) + "%", 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("armor_text_panel", false)) {
            drawPanel(ctx, client, "БРОНЯ  " + client.player.getArmor() + " / 20", 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("main_hand_panel", false)) {
            var stack = client.player.getMainHandStack();
            drawPanel(ctx, client, "РУКА  " + (stack.isEmpty() ? "ПУСТО" : stack.getName().getString() + " ×" + stack.getCount()), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("offhand_panel", false)) {
            var stack = client.player.getOffHandStack();
            drawPanel(ctx, client, "ВТОРАЯ РУКА  " + (stack.isEmpty() ? "ПУСТО" : stack.getName().getString() + " ×" + stack.getCount()), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("fps_panel", false)) {
            drawPanel(ctx, client, "FPS  " + client.getCurrentFps(), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("day_phase_panel", false)) {
            long time = Math.floorMod(client.world.getTimeOfDay(), 24000L);
            drawPanel(ctx, client, "ВРЕМЯ  " + (time < 6000 ? "УТРО" : time < 12000 ? "ДЕНЬ" : time < 18000 ? "ВЕЧЕР" : "НОЧЬ"), 8, leftY);
            leftY += 18;
        }
        if (VisualSettings.isEnabled("light_level_panel", false)) {
            drawPanel(ctx, client, "СВЕТ  " + client.world.getLightLevel(client.player.getBlockPos()) + " / 15", 8, leftY);
        }
        int batchY = 8;
        for (var feature : VisualFeatures.all()) {
            if (!feature.id().startsWith("batch40_") || !VisualSettings.isEnabled(feature.id(), false)) continue;
            String line = VisualFeatures.value(feature, client);
            drawPanel(ctx, client, line, 8, batchY);
            batchY += 18;
            if (batchY > sh - 20) break;
        }
    }

    private static void drawPanel(DrawContext ctx, MinecraftClient client, String text, int x, int y) {
        int width = client.textRenderer.getWidth(text);
        ctx.fill(x - 5, y - 3, x + width + 5, y + 12, 0xB8101713);
        ctx.fill(x - 5, y - 3, x - 3, y + 12, 0xFF63E6A5);
        ctx.drawTextWithShadow(client.textRenderer, text, x, y, 0xFFEAF7EF);
    }
}
