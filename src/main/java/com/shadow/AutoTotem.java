package com.shadow;

import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    private int delay = 0;
    private final int SWAP_DELAY = 4; 

    public AutoTotem() { super("AutoTotem"); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.currentScreen != null) return;
        if (mc.player.getOffHandStack().getItem() == Items.TOTEM_OF_UNDYING) { delay = 0; return; }
        if (delay > 0) { delay--; return; }

        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.TOTEM_OF_UNDYING) {
                int slot = i < 9 ? i + 36 : i;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, mc.player);
                delay = SWAP_DELAY;
                break;
            }
        }
    }
}
