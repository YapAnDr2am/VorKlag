package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import dev.vorklag.util.VisualUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;

public class BoxESP extends Module {
    public final Setting.Mode style = add(new Setting.Mode("Style", 0, "2D", "3D"));
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Num range = add(new Setting.Num("Range", 80, 10, 200, 5));

    public BoxESP() {
        super("Box ESP", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        for (LivingEntity e : VisualUtil.living(pr, players.value, mobs.value, animals.value, range.value)) {
            Box b = VisualUtil.box(pr, e);
            int c = VisualUtil.color(e);
            if (style.index == 1) {
                pr.box3(ctx, b, c, 1);
            } else {
                float[] r = pr.rect(b);
                if (r == null) continue;
                int x = Math.round(r[0]), y = Math.round(r[1]), w = Math.round(r[2] - r[0]), h = Math.round(r[3] - r[1]);
                Gfx.border(ctx, x - 1, y - 1, w + 2, h + 2, 0xAA000000);
                Gfx.border(ctx, x, y, w, h, c);
            }
        }
    }
}
