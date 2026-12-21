package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.BlockUtil;
import dev.vorklag.util.InventoryUtil;
import dev.vorklag.util.MoveUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Places a block under your feet while you move. */
public class Scaffold extends Module {
    public final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 1, 0, 6, 1));
    public final Setting.Bool lookAhead = add(new Setting.Bool("Look Ahead", true));
    public final Setting.Bool keepSlot = add(new Setting.Bool("Keep Slot", false));
    private int timer, prevSlot = -1;

    public Scaffold() {
        super("Scaffold", Category.PLAYER);
    }

    @Override
    public void onDisable() {
        if (prevSlot >= 0 && mc.player != null) InventoryUtil.select(mc.player, prevSlot);
        prevSlot = -1;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        if (--timer > 0) return;
        int slot = BlockUtil.findBlockSlot(p);
        if (slot < 0) return;

        Vec3d v = p.getVelocity();
        double ax = 0, az = 0;
        double[] d = MoveUtil.dir(p);
        if (lookAhead.value && d != null) {
            ax = d[0] * 0.35;
            az = d[1] * 0.35;
        } else if (lookAhead.value) {
            ax = v.x * 2;
            az = v.z * 2;
        }
        BlockPos under = BlockPos.ofFloored(p.getX() + ax, p.getY() - 0.5, p.getZ() + az);
        if (!BlockUtil.replaceable(under)) return;

        int cur = p.getInventory().getSelectedSlot();
        if (prevSlot < 0 && cur != slot) prevSlot = cur;
        InventoryUtil.select(p, slot);
        if (BlockUtil.placeAt(p, under)) timer = delay.i();
        if (!keepSlot.value && prevSlot >= 0) {
            InventoryUtil.select(p, prevSlot);
            prevSlot = -1;
        }
    }
}
