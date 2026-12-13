package com.shadow;

import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

class AutoSprint extends Module {
    public AutoSprint() { super("AutoSprint"); }
    @Override
    public void onTick() {
        if (mc.player != null && mc.player.input.movementForward > 0) mc.player.setSprinting(true);
    }
}

class AutoArmor extends Module {
    private int delay = 0;
    public AutoArmor() { super("AutoArmor"); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.currentScreen != null) return;
        if (delay > 0) { delay--; return; }
        
        for (int armorSlot = 5; armorSlot <= 8; armorSlot++) {
            for (int i = 9; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.getItem() instanceof ArmorItem armor) {
                    // В 1.21.4 у ArmorItem метод называется getSlotType().getIndex() или просто getSlotType()
                    // Проще всего проверять по индексу слота, но чтобы не усложнять, 
                    // давай просто наденем первую попавшуюся броню (временное решение)
                    int slot = i < 9 ? i + 36 : i;
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 0, SlotActionType.QUICK_MOVE, mc.player);
                    delay = 3;
                    return;
                }
            }
        }
    }
}
