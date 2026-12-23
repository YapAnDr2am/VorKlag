package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

/** Red squares where the light is 0 (hostile mobs can spawn). */
public class LightLevelOverlay extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 7, 3, 12, 1));
    private final List<BlockPos> spots = new ArrayList<>();
    private int timer;

    public LightLevelOverlay() {
        super("Light Level", Category.RENDER);
    }

    @Override
    public void onDisable() {
        spots.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || --timer > 0) return;
        timer = 10;
        List<BlockPos> list = new ArrayList<>();
        BlockPos base = mc.player.getBlockPos();
        int r = range.i();
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                for (int y = -3; y <= 2; y++) {
                    BlockPos pos = base.add(x, y, z);
                    if (!mc.world.getBlockState(pos).isSideSolidFullSquare(mc.world, pos, Direction.UP)) continue;
                    BlockPos above = pos.up();
                    if (!mc.world.getBlockState(above).isAir() || mc.world.getLightLevel(above) > 0) continue;
                    list.add(pos);
                    if (list.size() > 350) break;
                }
            }
        }
        spots.clear();
        spots.addAll(list);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        for (BlockPos pos : spots) {
            Box b = new Box(pos.getX() + 0.15, pos.getY() + 1.01, pos.getZ() + 0.15, pos.getX() + 0.85, pos.getY() + 1.02, pos.getZ() + 0.85);
            float[] r = pr.rect(b);
            if (r == null) continue;
            ctx.fill(Math.round(r[0]), Math.round(r[1]), Math.max(Math.round(r[0]) + 2, Math.round(r[2])), Math.max(Math.round(r[1]) + 2, Math.round(r[3])), 0x77FF3030);
        }
    }
}
