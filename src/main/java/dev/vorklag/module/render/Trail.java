package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Projection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

/** A fading line behind you in the theme colours. */
public class Trail extends Module {
    public final Setting.Num length = add(new Setting.Num("Length", 50, 10, 150, 5));
    public final Setting.Num thickness = add(new Setting.Num("Thickness", 2, 1, 4, 1));
    private final List<Vec3d> points = new ArrayList<>();

    public Trail() {
        super("Trail", Category.RENDER);
    }

    @Override
    public void onDisable() {
        points.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        Vec3d p = new Vec3d(mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ());
        if (points.isEmpty() || points.get(points.size() - 1).distanceTo(p) > 0.12) points.add(p);
        while (points.size() > length.i()) points.remove(0);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        float t = (System.currentTimeMillis() % 4000L) / 4000f;
        for (int i = 1; i < points.size(); i++) {
            float f = i / (float) points.size();
            pr.line3(ctx, points.get(i - 1), points.get(i), Colors.mulAlpha(Colors.gradient(t + f), f), thickness.i());
        }
    }
}
