package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Harvests ripe wheat/carrots/potatoes/beetroots around you and replants from your hotbar. */
public class AutoFarm extends Module {
    private static final Item[] SEEDS = {Items.WHEAT_SEEDS, Items.CARROT, Items.POTATO, Items.BEETROOT_SEEDS};
    public final Setting.Num range = add(new Setting.Num("Range", 4.0, 2.0, 5.0, 0.5));
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 2, 1, 10, 1));
    public final Setting.Bool replant = add(new Setting.Bool("Replant", true));
    private int timer;

    public AutoFarm() {
        super("Auto Farm", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (--timer > 0) return;
        timer = delay.i();

        int r = (int) Math.ceil(range.value);
        BlockPos base = p.getBlockPos();
        Vec3d eye = p.getEyePos();
        BlockPos plantSpot = null;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -2; dy <= 2; dy++) {
                    BlockPos pos = base.add(dx, dy, dz);
                    if (eye.distanceTo(Vec3d.ofCenter(pos)) > range.value) continue;
                    BlockState st = mc.world.getBlockState(pos);
                    if (st.getBlock() instanceof CropBlock cb && cb.isMature(st)) {
                        mc.interactionManager.attackBlock(pos, Direction.UP);
                        p.swingHand(Hand.MAIN_HAND);
                        return;
                    }
                    if (plantSpot == null && replant.value && st.isAir()
                            && mc.world.getBlockState(pos.down()).isOf(Blocks.FARMLAND)) {
                        plantSpot = pos;
                    }
                }
            }
        }
        if (plantSpot == null) return;
        int slot = -1;
        for (Item seed : SEEDS) {
            slot = InventoryUtil.findHotbar(p, seed);
            if (slot >= 0) break;
        }
        if (slot < 0) return;
        int prev = p.getInventory().getSelectedSlot();
        InventoryUtil.select(p, slot);
        BlockPos farmland = plantSpot.down();
        mc.interactionManager.interactBlock(p, Hand.MAIN_HAND,
                new BlockHitResult(new Vec3d(farmland.getX() + 0.5, farmland.getY() + 1.0, farmland.getZ() + 0.5), Direction.UP, farmland, false));
        p.swingHand(Hand.MAIN_HAND);
        InventoryUtil.select(p, prev);
    }
}
