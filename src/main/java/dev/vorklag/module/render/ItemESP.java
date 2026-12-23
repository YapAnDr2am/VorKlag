package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.EntityTracker;
import dev.vorklag.util.Fonts;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Boxes and labels for dropped items. */
public class ItemESP extends Module {
    public final Setting.Num range = add(new Setting.Num("Range", 48, 8, 128, 4));
    public final Setting.Bool labels = add(new Setting.Bool("Labels", true));

    public ItemESP() {
        super("Item ESP", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        if (mc.world == null) return;
        int shown = 0;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof ItemEntity ie) || shown > 90) continue;
            Vec3d lp = EntityTracker.lerp(ie, pr.partial);
            if (lp.distanceTo(pr.cam) > range.value) continue;
            Box b = ie.getBoundingBox().offset(lp.x - ie.getX(), lp.y - ie.getY(), lp.z - ie.getZ()).expand(0.06);
            float[] r = pr.rect(b);
            if (r == null) continue;
            shown++;
            Gfx.border(ctx, Math.round(r[0]), Math.round(r[1]), Math.round(r[2] - r[0]), Math.round(r[3] - r[1]), 0xFFFFD84D);
            if (labels.value) {
                String s = ie.getStack().getName().getString() + (ie.getStack().getCount() > 1 ? " x" + ie.getStack().getCount() : "");
                Gfx.text(ctx, mc.textRenderer, s, Math.round((r[0] + r[2]) / 2f) - Fonts.width(mc.textRenderer, s) / 2, Math.round(r[1]) - 10, 0xFFFFE9A8);
            }
        }
    }
}
