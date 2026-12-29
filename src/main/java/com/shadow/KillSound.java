package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;

import java.util.HashSet;
import java.util.Set;

public class KillEffects extends Module {
    public static boolean enabled = true;
    public static int particleCount = 24;

    private final Set<Integer> deadIds = new HashSet<>();

    public KillEffects() { super("KillEffects", false); }

    @Override
    public void onTick() {
        if (!enabled || mc.world == null || mc.player == null) return;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living)) continue;
            if (e == mc.player) continue;
            if (e instanceof PlayerEntity p && p.isCreative()) continue;

            if (!living.isAlive() && !deadIds.contains(e.getId())) {
                deadIds.add(e.getId());
                spawnBurst(living);
            }
        }

        deadIds.removeIf(id -> {
            Entity e = mc.world.getEntityById(id);
            return e == null || (e instanceof LivingEntity le && le.isAlive());
        });
    }

    private void spawnBurst(LivingEntity e) {
        if (mc.world == null) return;
        double x = e.getX();
        double y = e.getY() + e.getHeight() * 0.5;
        double z = e.getZ();

        for (int i = 0; i < particleCount; i++) {
            double dx = (mc.world.random.nextDouble() - 0.5) * 1.2;
            double dy = mc.world.random.nextDouble() * 1.0;
            double dz = (mc.world.random.nextDouble() - 0.5) * 1.2;

            mc.world.addParticle(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, dx, dy, dz);
            mc.world.addParticle(ParticleTypes.END_ROD, x, y, z, dx * 0.5, dy * 0.5, dz * 0.5);
            mc.world.addParticle(ParticleTypes.FLAME, x, y, z, dx, dy, dz);
        }
    }
}
