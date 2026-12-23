package com.shadow;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class CombatBundle extends Module {
    public boolean autoClicker = true;
    public boolean criticals = true;
    public boolean velocity = true;
    public boolean autoTotem = true;
    public boolean autoHeal = true;
    public boolean autoTool = true;
    public boolean autoRespawn = true;

    private int clickDelay = 0;
    private int totemDelay = 0;
    private int healDelay = 0;

    public CombatBundle() {
        super("CombatBundle", true);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        if (autoClicker) {
            if (clickDelay <= 0 && mc.options.attackKey.isPressed()) {
                clickDelay = 4;
            } else if (clickDelay > 0) clickDelay--;
        }

        if (criticals) {
            if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.ENTITY) {
                if (mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isClimbing()) {
                    mc.player.jump();
                }
            }
        }

        if (velocity) {
            if (mc.player.hurtTime > 0) {
                mc.player.setVelocity(
                    mc.player.getVelocity().x * 0.8,
                    mc.player.getVelocity().y,
                    mc.player.getVelocity().z * 0.8
                );
            }
        }

        if (autoTotem) {
            if (totemDelay <= 0) {
                if (mc.player.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
                    for (int i = 0; i < 36; i++) {
                        if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                            int slot = i < 9 ? i + 36 : i;
                            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, mc.player);
                            totemDelay = 4;
                            break;
                        }
                    }
                }
            } else totemDelay--;
        }

        if (autoHeal) {
            if (healDelay <= 0 && mc.player.getHealth() < 10) {
                for (int i = 0; i < 9; i++) {
                    if (mc.player.getInventory().getStack(i).getItem() == Items.GOLDEN_APPLE ||
                        mc.player.getInventory().getStack(i).getItem() == Items.POTION) {
                        mc.player.getInventory().selectedSlot = i;
                        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                        mc.player.swingHand(Hand.MAIN_HAND);
                        healDelay = 20;
                        break;
                    }
                }
            } else if (healDelay > 0) healDelay--;
        }

        if (autoTool && mc.world != null) {
            int bestSlot = -1;
            float bestSpeed = 0;
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                float speed = stack.getMiningSpeedMultiplier(mc.world.getBlockState(mc.player.getBlockPos().down()));
                if (speed > bestSpeed) { bestSpeed = speed; bestSlot = i; }
            }
            if (bestSlot != -1) mc.player.getInventory().selectedSlot = bestSlot;
        }

        if (autoRespawn && mc.player.isDead()) {
            mc.player.requestRespawn();
        }
    }
}
