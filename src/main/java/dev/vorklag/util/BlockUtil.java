package dev.vorklag.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class BlockUtil {
    private BlockUtil() {
    }

    /** Hotbar slot holding a plain full block that is safe to bridge with (no sand/gravel, chests, etc). */
    public static int findBlockSlot(ClientPlayerEntity p) {
        MinecraftClient mc = MinecraftClient.getInstance();
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isEmpty() || !(s.getItem() instanceof BlockItem bi)) continue;
            Block b = bi.getBlock();
            if (b instanceof FallingBlock) continue;
            BlockState st = b.getDefaultState();
            if (st.hasBlockEntity() || !st.isFullCube(mc.world, BlockPos.ORIGIN)) continue;
            return i;
        }
        return -1;
    }

    public static boolean replaceable(BlockPos pos) {
        MinecraftClient mc = MinecraftClient.getInstance();
        BlockState st = mc.world.getBlockState(pos);
        return st.isAir() || !st.getFluidState().isEmpty();
    }

    /** Places the block in the selected slot at pos against a neighbouring solid block. */
    public static boolean placeAt(ClientPlayerEntity p, BlockPos pos) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.interactionManager == null || !replaceable(pos)) return false;
        for (Direction dir : Direction.values()) {
            BlockPos nb = pos.offset(dir);
            if (replaceable(nb)) continue;
            Direction face = dir.getOpposite();
            Vec3d hitPos = Vec3d.ofCenter(nb).add(face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            if (p.getEyePos().distanceTo(hitPos) > 4.6) continue;
            mc.interactionManager.interactBlock(p, Hand.MAIN_HAND, new BlockHitResult(hitPos, face, nb, false));
            p.swingHand(Hand.MAIN_HAND);
            return true;
        }
        return false;
    }
}
