package com.shadow;

import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;

public class Bridging extends Module {
    private int delay = 0;
    private final int MIN_DELAY = 1;
    private final int MAX_DELAY = 3;

    public Bridging() {
        super("Bridging [BAN]", true);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (delay > 0) { delay--; return; }

        float pitch = mc.player.getPitch();
        if (pitch > 20 || pitch < -20) {
            ItemStack stack = mc.player.getMainHandStack();
            if (!(stack.getItem() instanceof BlockItem)) return;

            if (mc.crosshairTarget instanceof BlockHitResult hit) {
                delay = MIN_DELAY + (int) (Math.random() * (MAX_DELAY - MIN_DELAY + 1));
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
                mc.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }
}
