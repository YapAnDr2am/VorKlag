package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

public class ChunkBorders extends Module {
    public final Setting.Num vertical = add(new Setting.Num("Vertical Range", 24, 8, 64, 8));

    public ChunkBorders() {
        super("Chunk Borders", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        if (mc.player == null) return;
        int cx = Math.floorDiv((int) Math.floor(mc.player.getX()), 16) * 16;
        int cz = Math.floorDiv((int) Math.floor(mc.player.getZ()), 16) * 16;
        double y0 = mc.player.getY() - vertical.value, y1 = mc.player.getY() + vertical.value;
        int accent = Colors.accent();
        for (int i = 0; i <= 1; i++) {
            for (int j = 0; j <= 1; j++) {
                double x = cx + i * 16, z = cz + j * 16;
                pr.line3(ctx, new Vec3d(x, y0, z), new Vec3d(x, y1, z), accent, 1);
            }
        }
        int yBase = (int) Math.floor(mc.player.getY() / 16.0) * 16;
        for (int k = -1; k <= 2; k++) {
            double y = yBase + k * 16;
            if (y < y0 || y > y1) continue;
            Vec3d a = new Vec3d(cx, y, cz), b = new Vec3d(cx + 16, y, cz), c = new Vec3d(cx + 16, y, cz + 16), d = new Vec3d(cx, y, cz + 16);
            pr.line3(ctx, a, b, 0xFFFFD84D, 1);
            pr.line3(ctx, b, c, 0xFFFFD84D, 1);
            pr.line3(ctx, c, d, 0xFFFFD84D, 1);
            pr.line3(ctx, d, a, 0xFFFFD84D, 1);
        }
    }
}
