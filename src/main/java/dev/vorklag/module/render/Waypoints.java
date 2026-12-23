package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Projection;
import dev.vorklag.util.WaypointStore;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

/** Markers for saved places. Add them with /vk waypoint add <name>. Off-screen ones point to the screen edge. */
public class Waypoints extends Module {
    public final Setting.Bool distance = add(new Setting.Bool("Distance", true));
    public final Setting.Num maxDist = add(new Setting.Num("Max Distance", 2000, 100, 10000, 100));

    public Waypoints() {
        super("Waypoints", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        String dim = WaypointStore.dimension();
        float t = (System.currentTimeMillis() % 4000L) / 4000f;
        int i = 0;
        for (WaypointStore.Waypoint w : WaypointStore.LIST) {
            if (!w.dim.equals(dim)) continue;
            Vec3d p = new Vec3d(w.x + 0.5, w.y + 1.0, w.z + 0.5);
            double d = p.distanceTo(pr.cam);
            if (d > maxDist.value) continue;
            float[] e = pr.edge(p, 14);
            int x = Math.round(e[0]), y = Math.round(e[1]);
            int col = Colors.gradient(t + (i++) * 0.13f);
            ctx.fill(x - 3, y - 3, x + 3, y + 3, col);
            String s = w.name + (distance.value ? "  " + (int) d + "m" : "");
            int tw = Fonts.width(mc.textRenderer, s);
            int tx = Math.max(2, Math.min(pr.w - tw - 2, x - tw / 2));
            Gfx.round(ctx, tx - 3, y - 18, tw + 6, 12, 3, Colors.bg(205));
            Gfx.text(ctx, mc.textRenderer, s, tx, y - 16, e[2] > 0.5f ? 0xFFFFFFFF : col);
        }
    }
}
