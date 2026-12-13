package com.shadow;

import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class TrapRadar extends Module {
    public TrapRadar() { super("TrapRadar"); }

    public String getTrapInfo() {
        if (mc.player == null || mc.world == null) return "";
        int radius = 5;
        BlockPos playerPos = mc.player.getBlockPos();
        StringBuilder traps = new StringBuilder();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    BlockState state = mc.world.getBlockState(pos);

                    if (state.isOf(Blocks.TRIPWIRE) || state.isOf(Blocks.TRIPWIRE_HOOK)) {
                        traps.append("§cTripline §7").append(pos.getX()).append(",").append(pos.getY()).append(",").append(pos.getZ()).append("\n");
                    } else if (state.isOf(Blocks.STONE_PRESSURE_PLATE) || state.isOf(Blocks.OAK_PRESSURE_PLATE)) {
                        traps.append("§ePlate §7").append(pos.getX()).append(",").append(pos.getY()).append(",").append(pos.getZ()).append("\n");
                    } else if (state.isOf(Blocks.TNT) || state.isOf(Blocks.TRAPPED_CHEST)) {
                        traps.append("§4Trap Chest/TNT §7").append(pos.getX()).append(",").append(pos.getY()).append(",").append(pos.getZ()).append("\n");
                    }
                }
            }
        }
        return traps.toString();
    }
}
