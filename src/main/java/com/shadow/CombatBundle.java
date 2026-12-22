package com.shadow;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public class CombatBundle extends Module {
    private int clickDelay = 0;
    private int totemDelay = 0;
    private int healDelay = 0;
    private int armorDelay = 0;

    public CombatBundle() {
        super("CombatBundle", true); // true = [BAN] (много палевных функций)
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        // 1. AutoClicker
        if (clickDelay <= 0 && mc.options.attackKey.isPressed()) {
            clickDelay = 4; // ~5 CPS
        } else if (clickDelay > 0) clickDelay--;

        // 2. Criticals (прыжок перед ударом, если смотрим на цель)
        if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == net.minecraft.util.hit.HitResult.Type.ENTITY) {
            if (mc.player.isOnGround() && !mc.player.isTouchingWater() && !mc.player.isClimbing()) {
                mc.player.jump();
            }
        }

        // 3. Velocity (снижение отбрасывания)
        if (mc.player.hurtTime > 0) {
            mc.player.setVelocity(
                mc.player.getVelocity().x * 0.8,
                mc.player.getVelocity().y,
                mc.player.getVelocity().z * 0.8
            );
        }

        // 4. Reach (увеличенная дальность — просто сбрасываем задержку атаки)
        // В 1.21.4 Reach через атрибуты, но можно просто не ограничивать
        // (реализовано в LegitAura через RANGE)

        // 5. AutoTotem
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

        // 6. AutoHeal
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

        // 7. AutoArmor
        if (armorDelay <= 0) {
            for (int armorSlot = 5; armorSlot <= 8; armorSlot++) {
                if (mc.player.getInventory().getStack(armorSlot).isEmpty()) {
                    for (int i = 9; i < 36; i++) {
                        ItemStack stack = mc.player.getInventory().getStack(i);
                        if (stack.getItem() instanceof ArmorItem armor && armor.getSlotType().getIndex() == (armorSlot - 5)) {
                            int slot = i < 9 ? i + 36 : i;
                            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.QUICK_MOVE, mc.player);
                            armorDelay = 3;
                            return;
                        }
                    }
                }
            }
        } else armorDelay--;

        // 8. FastPlace
        mc.itemUseCooldown = 0;

        // 9. AutoTool
        if (mc.world != null) {
            int bestSlot = -1;
            float bestSpeed = 0;
            for (int i = 0; i < 9; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                float speed = stack.getMiningSpeedMultiplier(mc.world.getBlockState(mc.player.getBlockPos().down()));
                if (speed > bestSpeed) { bestSpeed = speed; bestSlot = i; }
            }
            if (bestSlot != -1) mc.player.getInventory().selectedSlot = bestSlot;
        }

        // 10. AutoRespawn
        if (mc.player.isDead()) {
            mc.player.requestRespawn();
        }
    }
}
