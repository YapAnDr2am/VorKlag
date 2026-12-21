package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.BlockUtil;
import dev.vorklag.util.InventoryUtil;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;

/** Builds a bridge in front of you while you walk forward and there is nothing under the next step. */
public class AutoBridge extends Module {
    public final Setting.Num reach = add(new Setting.Num("Blocks Ahead", 1, 1, 3, 1));
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 2, 0, 8, 1));
    private int timer;

    public AutoBridge() {
        super("Auto Bridge", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null || !p.isOnGround()) return;
        if (--timer > 0) return;
        double[] d = MoveUtil.dir(p);
        if (d == null) return;
        int slot = BlockUtil.findBlockSlot(p);
        if (slot < 0) return;
        int prev = p.getInventory().getSelectedSlot();
        for (int i = 1; i <= reach.i(); i++) {
            BlockPos pos = BlockPos.ofFloored(p.getX() + d[0] * (0.4 + i * 0.8), p.getY() - 0.5, p.getZ() + d[1] * (0.4 + i * 0.8));
            if (!BlockUtil.replaceable(pos)) continue;
            InventoryUtil.select(p, slot);
            if (BlockUtil.placeAt(p, pos)) timer = delay.i();
            break;
        }
        InventoryUtil.select(p, prev);
    }
}
