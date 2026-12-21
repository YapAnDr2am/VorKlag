package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/** Switches to the fastest tool for the block you are mining. */
public class AutoTool extends Module {
    public final Setting.Bool switchBack = add(new Setting.Bool("Switch Back", true));
    private int prev = -1;

    public AutoTool() {
        super("AutoTool", Category.PLAYER);
    }

    @Override
    public void onDisable() {
        if (prev >= 0 && mc.player != null) InventoryUtil.select(mc.player, prev);
        prev = -1;
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.currentScreen != null) return;
        boolean mining = mc.options.attackKey.isPressed()
                && mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK;
        if (mining) {
            BlockState st = mc.world.getBlockState(((BlockHitResult) mc.crosshairTarget).getBlockPos());
            if (st.isAir()) return;
            int cur = p.getInventory().getSelectedSlot();
            int best = cur;
            float bestSpeed = p.getInventory().getStack(cur).getMiningSpeedMultiplier(st);
            for (int i = 0; i < 9; i++) {
                float sp = p.getInventory().getStack(i).getMiningSpeedMultiplier(st);
                if (sp > bestSpeed + 0.1f) {
                    bestSpeed = sp;
                    best = i;
                }
            }
            if (best != cur) {
                if (prev < 0) prev = cur;
                InventoryUtil.select(p, best);
            }
        } else if (prev >= 0) {
            if (switchBack.value) InventoryUtil.select(p, prev);
            prev = -1;
        }
    }
}
