package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;

/** A coloured outline around the block you are looking at. */
public class BlockHighlight extends Module {
    public final Setting.Num thickness = add(new Setting.Num("Thickness", 2, 1, 4, 1));

    public BlockHighlight() {
        super("Block Highlight", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        if (mc.world == null || !(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        float t = (System.currentTimeMillis() % 3000L) / 3000f;
        pr.box3(ctx, new Box(hit.getBlockPos()).expand(0.003), Colors.gradient(t), thickness.i());
    }
}
