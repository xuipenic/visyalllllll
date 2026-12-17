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
    private static int previousHurtTime;
    private static int damageFlash;
    private static int pickupFlash;
    private static final Map<Integer, Integer> previousCounts = new HashMap<>();

    private VisualOverhaul() {}

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            previousCounts.clear();
            previousHurtTime = 0;
            return;
        }
        tick++;
        var player = client.player;

        if (VisualSettings.isEnabled("ambient_aura", false) && tick % 4 == 0) {
            double angle = tick * 0.19;
            double radius = 0.62;
            client.world.addParticle(ParticleTypes.END_ROD,
                    player.getX() + Math.cos(angle) * radius,
                    player.getY() + 0.35 + (tick % 12) * 0.07,
                    player.getZ() + Math.sin(angle) * radius,
                    0, 0.015, 0);
        }

        if (VisualSettings.isEnabled("footstep_trail", false)
                && player.isOnGround() && player.isSprinting()
                && Math.hypot(player.getVelocity().x, player.getVelocity().z) > 0.04 && tick % 5 == 0) {
            client.world.addParticle(ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 0.08, player.getZ(),
                    0, 0.015, 0);
        }

        if (player.hurtTime > previousHurtTime && player.hurtTime > 0
                && VisualSettings.isEnabled("damage_flash", false)) {
            damageFlash = 7;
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
            int selected = client.player.getInventory().selectedSlot;
            int x = client.getWindow().getScaledWidth() / 2 - 91 + selected * 20;
            int y = client.getWindow().getScaledHeight() - 23;
            ctx.drawBorder(x, y, 22, 22, 0xFF63E6A5);
        }
        if (VisualSettings.isEnabled("custom_health_bar", false)) {
            int x = client.getWindow().getScaledWidth() / 2 - 91;
            int y = client.getWindow().getScaledHeight() - 49;
            float max = Math.max(1.0F, client.player.getMaxHealth());
            float health = MathHelper.clamp(client.player.getHealth() / max, 0.0F, 1.0F);
            ctx.fill(x, y, x + 182, y + 5, 0xCC101A14);
            ctx.fill(x, y, x + Math.round(182 * health), y + 5, 0xFF55E69A);
            ctx.drawBorder(x, y, 182, 5, 0xFFB8FFD5);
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
    }
}
