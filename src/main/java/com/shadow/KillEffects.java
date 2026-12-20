package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;

public class KillEffects extends Module {
    public KillEffects() {
        super("KillEffects", false);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        // Если игрок убил кого-то (можно проверять через mc.player.getRecentDamageSource() или список сущностей)
        // Упрощенно: если рядом с игроком есть сущность с низким ХП (или умершая)
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof LivingEntity && entity != mc.player && !entity.isAlive()) {
                // Спавним частицы на месте смерти
                mc.world.addParticle(ParticleTypes.EXPLOSION, entity.getX(), entity.getY(), entity.getZ(), 0, 0, 0);
                mc.world.addParticle(ParticleTypes.FLAME, entity.getX(), entity.getY(), entity.getZ(), 0.1, 0.1, 0.1);
            }
        }
    }
}
