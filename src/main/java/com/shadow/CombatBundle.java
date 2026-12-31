package com.shadow;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class CombatBundle extends Module {
    public boolean autoClicker = false;
    public boolean criticals = false;
    public boolean velocity = false;
    public boolean autoTotem = false;
    public boolean autoHeal = false;
    public boolean autoTool = false;
    public boolean autoRespawn = false;

    public float healThreshold = 6.0f;
    public int healDelayTicks = 20;
    public int totemDelayTicks = 4;
    public int clickDelayTicks = 2;

    private int healCooldown = 0;
    private int totemCooldown = 0;
    private int clickCooldown = 0;
    private int critCooldown = 0;

    private boolean eating = false;
    private int savedEatSlot = -1;
    private int eatTicks = 0;

    private int savedToolSlot = -1;

    public CombatBundle() { super("CombatBundle", false); }

    @Override
    public void onDisable() {
        stopEating();
        restoreToolSlot();
        if (mc.options != null) mc.options.attackKey.setPressed(false);
    }

    @Override
    public void onTick() {
        if (!isEnabled() || mc.player == null || mc.world == null) return;

        if (healCooldown > 0) healCooldown--;
        if (totemCooldown > 0) totemCooldown--;
        if (clickCooldown > 0) clickCooldown--;
        if (critCooldown > 0) critCooldown--;

        if (autoRespawn) doAutoRespawn();
        if (mc.player.isDead()) return;

        if (autoTotem) doAutoTotem();
        if (autoHeal) doAutoHeal();
        if (autoTool) doAutoTool();
        if (criticals) doCriticals();
        if (autoClicker) doAutoClicker();
        if (velocity) doVelocity();
    }

    // ===== AutoHeal: легитное поедание с возвратом слота =====
    private void doAutoHeal() {
        PlayerEntity p = mc.player;
        if (p == null) return;

        boolean needHeal = p.getHealth() + p.getAbsorptionAmount() <= healThreshold;

        if (!needHeal) {
            if (eating) stopEating();
            return;
        }

        if (healCooldown > 0 && !eating) return;

        if (!eating) {
            int slot = findAppleSlot(p);
            if (slot == -1) return;

            savedEatSlot = p.getInventory().selectedSlot;
            p.getInventory().selectedSlot = slot;
            mc.options.useKey.setPressed(true);
            eating = true;
            eatTicks = 0;
        } else {
            eatTicks++;
            mc.options.useKey.setPressed(true);
            if (eatTicks > 4 && !p.isUsingItem()) {
                stopEating();
            } else if (eatTicks > 45) {
                stopEating();
            }
        }
    }

    private int findAppleSlot(PlayerEntity p) {
        int golden = -1, regular = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            if (st.isOf(Items.ENCHANTED_GOLDEN_APPLE)) return i;
            if (st.isOf(Items.GOLDEN_APPLE) && golden == -1) golden = i;
            if (st.isOf(Items.APPLE) && regular == -1) regular = i;
        }
        return golden != -1 ? golden : regular;
    }

    private void stopEating() {
        if (mc.options != null) mc.options.useKey.setPressed(false);
        if (mc.player != null && savedEatSlot >= 0 && savedEatSlot < 9) {
            mc.player.getInventory().selectedSlot = savedEatSlot;
        }
        eating = false;
        savedEatSlot = -1;
        eatTicks = 0;
        healCooldown = healDelayTicks;
    }

    // ===== AutoTotem: свап в offhand через clickSlot =====
    private void doAutoTotem() {
        PlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || totemCooldown > 0) return;
        if (mc.currentScreen != null) return;
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        int totemInvSlot = findTotemSlot(p);
        if (totemInvSlot == -1) return;

        int containerSlot = (totemInvSlot < 9) ? (totemInvSlot + 36) : totemInvSlot;
        int syncId = p.playerScreenHandler.syncId;

        mc.interactionManager.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, p);
        mc.interactionManager.clickSlot(syncId, 45, 0, SlotActionType.PICKUP, p);
        if (!p.playerScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, p);
        }

        totemCooldown = Math.max(2, totemDelayTicks);
    }

    private int findTotemSlot(PlayerEntity p) {
        for (int i = 9; i < 36; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (!st.isEmpty() && st.isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }

    // ===== AutoClicker: удар по кулдауну =====
    private void doAutoClicker() {
        PlayerEntity p = mc.player;
        if (p == null || mc.interactionManager == null || eating) return;
        if (mc.currentScreen != null || clickCooldown > 0) return;

        if (mc.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            if (target instanceof LivingEntity living && living.isAlive() && target != p) {
                if (p.getAttackCooldownProgress(0.5f) >= 0.92f) {
                    mc.interactionManager.attackEntity(p, target);
                    p.swingHand(Hand.MAIN_HAND);
                    clickCooldown = Math.max(1, clickDelayTicks);
                }
            }
        }
    }

    // ===== AutoTool: возврат слота =====
    private void doAutoTool() {
        PlayerEntity p = mc.player;
        if (p == null || mc.world == null || eating) return;

        boolean miningBlock = mc.options.attackKey.isPressed()
                && mc.crosshairTarget != null
                && mc.crosshairTarget.getType() == HitResult.Type.BLOCK;

        if (!miningBlock) { restoreToolSlot(); return; }

        BlockHitResult blockHit = (BlockHitResult) mc.crosshairTarget;
        BlockState state = mc.world.getBlockState(blockHit.getBlockPos());
        if (state.isAir()) { restoreToolSlot(); return; }

        int currentSlot = p.getInventory().selectedSlot;
        int bestSlot = currentSlot;
        float bestSpeed = p.getInventory().getStack(currentSlot).getMiningSpeedMultiplier(state);

        for (int i = 0; i < 9; i++) {
            ItemStack st = p.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            float speed = st.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed + 0.1f) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }

        if (bestSlot != currentSlot) {
            if (savedToolSlot == -1) savedToolSlot = currentSlot;
            p.getInventory().selectedSlot = bestSlot;
        }
    }

    private void restoreToolSlot() {
        if (savedToolSlot != -1) {
            if (mc.player != null && savedToolSlot >= 0 && savedToolSlot < 9) {
                mc.player.getInventory().selectedSlot = savedToolSlot;
            }
            savedToolSlot = -1;
        }
    }

    // ===== Criticals: мягкий подскок =====
    private void doCriticals() {
        PlayerEntity p = mc.player;
        if (p == null || eating || critCooldown > 0) return;

        boolean targetingLiving = mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living.isAlive()
                && living != p;

        if (targetingLiving
                && mc.options.attackKey.isPressed()
                && p.isOnGround()
                && !p.isTouchingWater()
                && !p.isInLava()
                && !p.isClimbing()
                && p.getAttackCooldownProgress(0.5f) >= 0.85f) {
            p.setVelocity(p.getVelocity().x, 0.11, p.getVelocity().z);
            p.setOnGround(false);
            critCooldown = 6;
        }
    }

    // ===== Velocity =====
    private void doVelocity() {
        PlayerEntity p = mc.player;
        if (p == null) return;
        if (p.hurtTime == p.maxHurtTime - 1 && p.hurtTime > 0) {
            p.setVelocity(p.getVelocity().x * 0.65, p.getVelocity().y, p.getVelocity().z * 0.65);
        }
    }

    // ===== AutoRespawn =====
    private void doAutoRespawn() {
        if (mc.player != null && mc.player.isDead()) mc.player.requestRespawn();
    }
}
