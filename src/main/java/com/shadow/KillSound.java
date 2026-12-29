package com.shadow;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.HashSet;
import java.util.Set;

public class KillSound extends Module {
    public static boolean enabled = true;
    public static float volume = 1.0f;
    public static float pitch = 1.0f;

    private final Set<Integer> deadIds = new HashSet<>();

    public KillSound() { super("KillSound", false); }

    @Override
    public void onTick() {
        if (!enabled || mc.world == null || mc.player == null) return;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living)) continue;
            if (e == mc.player) continue;
            if (e instanceof PlayerEntity p && p.isCreative()) continue;

            if (!living.isAlive() && !deadIds.contains(e.getId())) {
                deadIds.add(e.getId());
                playKill();
            }
        }

        deadIds.removeIf(id -> {
            Entity e = mc.world.getEntityById(id);
            return e == null || (e instanceof LivingEntity le && le.isAlive());
        });
    }

    private void playKill() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, volume, pitch);
    }
}
