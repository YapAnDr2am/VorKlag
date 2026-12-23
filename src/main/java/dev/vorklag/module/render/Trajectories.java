package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Colors;
import dev.vorklag.util.Projection;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Predicted flight path of the arrow / pearl / snowball / potion you are about to throw. */
public class Trajectories extends Module {
    public final Setting.Num steps = add(new Setting.Num("Max Steps", 120, 30, 250, 10));

    public Trajectories() {
        super("Trajectories", Category.RENDER);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        Item it = p.getMainHandStack().getItem();
        double speed, gravity;
        if (it == Items.BOW) {
            if (!p.isUsingItem()) return;
            float power = BowItem.getPullProgress(p.getItemUseTime());
            if (power < 0.1f) return;
            speed = power * 3.0;
            gravity = 0.05;
        } else if (it == Items.ENDER_PEARL || it == Items.SNOWBALL || it == Items.EGG) {
            speed = 1.5;
            gravity = 0.03;
        } else if (it == Items.SPLASH_POTION || it == Items.LINGERING_POTION) {
            speed = 0.5;
            gravity = 0.05;
        } else if (it == Items.EXPERIENCE_BOTTLE) {
            speed = 0.7;
            gravity = 0.07;
        } else if (it == Items.TRIDENT) {
            speed = 2.5;
            gravity = 0.05;
        } else {
            return;
        }
        Vec3d pos = p.getEyePos().subtract(0, 0.1, 0);
        Vec3d vel = Vec3d.fromPolar(p.getPitch(), p.getYaw()).multiply(speed);
        float t = (System.currentTimeMillis() % 3000L) / 3000f;
        Vec3d landing = null;
        for (int i = 0; i < steps.i(); i++) {
            Vec3d next = pos.add(vel);
            BlockPos bp = BlockPos.ofFloored(next);
            if (!mc.world.getBlockState(bp).getCollisionShape(mc.world, bp).isEmpty()) {
                landing = pos;
                pr.line3(ctx, pos, next, Colors.gradient(t + i * 0.01f), 2);
                break;
            }
            pr.line3(ctx, pos, next, Colors.gradient(t + i * 0.01f), 1);
            pos = next;
            vel = vel.multiply(0.99).subtract(0, gravity, 0);
        }
        if (landing != null) {
            double s = 0.25;
            pr.line3(ctx, landing.add(-s, 0, 0), landing.add(s, 0, 0), 0xFFFFFFFF, 2);
            pr.line3(ctx, landing.add(0, 0, -s), landing.add(0, 0, s), 0xFFFFFFFF, 2);
        }
    }
}
