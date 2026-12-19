package com.shadow;

import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;

public class Bridging extends Module {
    private int delay = 0;
    private final int MIN_DELAY = 4; // 4 тика = ~5 CPS (человеческая скорость)
    private final int MAX_DELAY = 7;

    public Bridging() {
        super("Bridging", false); // false = не палевный (легитный)
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (delay > 0) { delay--; return; }

        // Условие: игрок идет назад (S) и смотрит вниз (pitch > 20)
        if (mc.player.input.movementForward < 0 && mc.player.getPitch() > 20) {
            // Проверяем, что в руке блок
            ItemStack stack = mc.player.getMainHandStack();
            if (!(stack.getItem() instanceof BlockItem)) return;

            // Проверяем, что под ногами пусто (чтобы не ставить в блок)
            if (!mc.world.getBlockState(mc.player.getBlockPos().down()).isAir()) return;

            // Смотрим на блок под ногами (или на грань рядом)
            if (mc.crosshairTarget instanceof BlockHitResult hit) {
                // Небольшая рандомная задержка (человеческая реакция)
                delay = MIN_DELAY + (int) (Math.random() * (MAX_DELAY - MIN_DELAY + 1));
                
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }
}
