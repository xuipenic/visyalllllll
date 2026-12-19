package ru.xuipenic.minevisuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Client-side cosmetic particles when a nearby living entity dies. */
public final class KillEffects {
    private static final Map<Integer, Float> LAST_HEALTH = new HashMap<>();
    private static final Set<Integer> SEEN = new HashSet<>();

    private KillEffects() {}

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            LAST_HEALTH.clear();
            SEEN.clear();
            return;
        }

        SEEN.clear();
        for (LivingEntity entity : client.world.getEntitiesByClass(
                LivingEntity.class,
                client.player.getBoundingBox().expand(40.0),
                e -> e != client.player)) {
            int id = entity.getId();
            SEEN.add(id);
            float health = entity.getHealth();
            Float previous = LAST_HEALTH.put(id, health);

            // The attacker's identity is not consistently available on the client.
            // Detect the replicated health transition instead of relying on getAttacker().
            if (previous != null && previous > 0.0F && health <= 0.0F) {
                spawn(client, entity);
            }
        }
        LAST_HEALTH.keySet().removeIf(id -> !SEEN.contains(id));
    }

    private static void spawn(MinecraftClient client, LivingEntity target) {
        var world = client.world;
        double x = target.getX();
        double y = target.getY() + target.getHeight() * 0.55;
        double z = target.getZ();

        if (VisualSettings.isEnabled("kill_emerald", true)) {
            for (int i = 0; i < 24; i++) {
                double angle = Math.PI * 2.0 * i / 24.0;
                world.addParticle(ParticleTypes.HAPPY_VILLAGER, false, false, x, y, z,
                        Math.cos(angle) * 0.22, 0.08 + (i % 4) * 0.035, Math.sin(angle) * 0.22);
            }
        }
        if (VisualSettings.isEnabled("kill_lightning", false)) {
            for (int i = 0; i < 18; i++) {
                double angle = Math.PI * 2.0 * i / 18.0;
                world.addParticle(ParticleTypes.ELECTRIC_SPARK, false, false, x, y, z,
                        Math.cos(angle) * 0.18, 0.12 + (i % 3) * 0.06, Math.sin(angle) * 0.18);
            }
        }
        if (VisualSettings.isEnabled("kill_soul", false)) {
            for (int i = 0; i < 22; i++) {
                double angle = Math.PI * 2.0 * i / 22.0;
                world.addParticle(ParticleTypes.SOUL, false, false, x, y, z,
                        Math.cos(angle) * 0.12, 0.08 + (i % 5) * 0.04, Math.sin(angle) * 0.12);
            }
        }
        if (VisualSettings.isEnabled("kill_star", false)) {
            for (int i = 0; i < 20; i++) {
                double angle = Math.PI * 2.0 * i / 20.0;
                world.addParticle(ParticleTypes.END_ROD, false, false, x, y, z,
                        Math.cos(angle) * 0.16, 0.10 + (i % 4) * 0.05, Math.sin(angle) * 0.16);
            }
        }
        if (VisualSettings.isEnabled("kill_black_hole", false)) {
            // A compact cosmetic singularity: particles spiral inward around the defeated entity.
            for (int i = 0; i < 72; i++) {
                double angle = Math.PI * 2.0 * i / 72.0;
                double radius = 0.65 + (i % 6) * 0.11;
                double px = x + Math.cos(angle) * radius;
                double pz = z + Math.sin(angle) * radius;
                double inward = 0.035 + (i % 4) * 0.008;
                double swirl = 0.045;
                world.addParticle(ParticleTypes.PORTAL, false, false, px, y + Math.sin(angle * 3.0) * 0.18, pz,
                        -Math.cos(angle) * inward - Math.sin(angle) * swirl,
                        0.025 + (i % 5) * 0.012,
                        -Math.sin(angle) * inward + Math.cos(angle) * swirl);
            }
            for (int i = 0; i < 18; i++) {
                double angle = Math.PI * 2.0 * i / 18.0;
                world.addParticle(ParticleTypes.LARGE_SMOKE, false, false,
                        x + Math.cos(angle) * 0.35, y, z + Math.sin(angle) * 0.35,
                        -Math.cos(angle) * 0.035, 0.025, -Math.sin(angle) * 0.035);
            }
        }
        if (VisualSettings.isEnabled("kill_fire", false)) {
            for (int i = 0; i < 28; i++) {
                double angle = Math.PI * 2.0 * i / 28.0;
                world.addParticle(ParticleTypes.FLAME, false, false, x + Math.cos(angle) * 0.55, y, z + Math.sin(angle) * 0.55,
                        Math.cos(angle) * 0.025, 0.07, Math.sin(angle) * 0.025);
            }
        }
    }
}
