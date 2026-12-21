package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.CombatUtil;
import dev.vorklag.util.InventoryUtil;
import dev.vorklag.util.Targets;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Simplified crystal PvP: places crystals on obsidian near the closest player and breaks them. */
public class AutoCrystal extends Module {
    public final Setting.Num targetRange = add(new Setting.Num("Target Range", 9, 4, 14, 1));
    public final Setting.Num range = add(new Setting.Num("Range", 4.5, 2.0, 6.0, 0.1));
    public final Setting.Num placeDelay = add(new Setting.Num("Place Delay", 2, 0, 10, 1));
    public final Setting.Num breakDelay = add(new Setting.Num("Break Delay", 1, 0, 10, 1));
    public final Setting.Num minSelfDist = add(new Setting.Num("Min Self Distance", 3.0, 1.0, 6.0, 0.5));
    public final Setting.Num minHealth = add(new Setting.Num("Min Health", 8, 1, 20, 1));
    public final Setting.Bool place = add(new Setting.Bool("Place", true));
    public final Setting.Bool breakIt = add(new Setting.Bool("Break", true));
    public final Setting.Bool autoSwitch = add(new Setting.Bool("Auto Switch", true));

    private int placeT, breakT;

    public AutoCrystal() {
        super("AutoCrystal", Category.COMBAT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (p.getHealth() < minHealth.value || CombatUtil.busyUsingItem(p)) return;

        PlayerEntity tgt = null;
        double bd = Double.MAX_VALUE;
        for (PlayerEntity e : mc.world.getPlayers()) {
            if (e == p || !e.isAlive() || e.isSpectator() || !Targets.allowed(e)) continue;
            double d = p.distanceTo(e);
            if (d <= targetRange.value && d < bd) {
                bd = d;
                tgt = e;
            }
        }
        if (tgt == null) return;

        Vec3d eye = p.getEyePos();
        Vec3d self = new Vec3d(p.getX(), p.getY(), p.getZ());
        Vec3d tc = new Vec3d(tgt.getX(), tgt.getY() + 0.9, tgt.getZ());

        if (breakIt.value && --breakT <= 0) {
            EndCrystalEntity best = null;
            double dBest = Double.MAX_VALUE;
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof EndCrystalEntity c) || !c.isAlive()) continue;
                Vec3d cc = c.getBoundingBox().getCenter();
                double de = eye.distanceTo(cc);
                if (de > range.value || cc.distanceTo(tc) > 7.0 || cc.distanceTo(self) < minSelfDist.value) continue;
                if (de < dBest) {
                    dBest = de;
                    best = c;
                }
            }
            if (best != null) {
                mc.interactionManager.attackEntity(p, best);
                p.swingHand(Hand.MAIN_HAND);
                breakT = breakDelay.i();
            }
        }

        if (place.value && --placeT <= 0) {
            placeT = placeDelay.i();
            doPlace(p, eye, self, tc);
        }
    }

    private void doPlace(ClientPlayerEntity p, Vec3d eye, Vec3d self, Vec3d tc) {
        Hand hand = null;
        int prev = -1;
        if (p.getOffHandStack().isOf(Items.END_CRYSTAL)) {
            hand = Hand.OFF_HAND;
        } else if (p.getMainHandStack().isOf(Items.END_CRYSTAL)) {
            hand = Hand.MAIN_HAND;
        } else if (autoSwitch.value) {
            int s = InventoryUtil.findHotbar(p, Items.END_CRYSTAL);
            if (s >= 0) {
                prev = p.getInventory().getSelectedSlot();
                InventoryUtil.select(p, s);
                hand = Hand.MAIN_HAND;
            }
        }
        if (hand == null) return;

        BlockPos base = BlockPos.ofFloored(eye.x, eye.y, eye.z);
        BlockPos best = null;
        double bestScore = 0.0;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -3; dy <= 2; dy++) {
                    BlockPos pos = base.add(dx, dy, dz);
                    var st = mc.world.getBlockState(pos);
                    if (!st.isOf(Blocks.OBSIDIAN) && !st.isOf(Blocks.BEDROCK)) continue;
                    if (!mc.world.getBlockState(pos.up()).isAir() || !mc.world.getBlockState(pos.up(2)).isAir()) continue;
                    Vec3d cpos = new Vec3d(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
                    if (eye.distanceTo(cpos) > range.value) continue;
                    double dT = cpos.distanceTo(tc), dS = cpos.distanceTo(self);
                    if (dT > 6.0 || dS < minSelfDist.value) continue;
                    double score = (12.0 - dT) - 0.7 * Math.max(0.0, 12.0 - dS);
                    if (score <= bestScore) continue;
                    Box area = new Box(pos.getX(), pos.getY() + 1, pos.getZ(), pos.getX() + 1, pos.getY() + 3, pos.getZ() + 1);
                    if (!mc.world.getOtherEntities(null, area).isEmpty()) continue;
                    bestScore = score;
                    best = pos;
                }
            }
        }
        if (best != null) {
            BlockHitResult hit = new BlockHitResult(
                    new Vec3d(best.getX() + 0.5, best.getY() + 1.0, best.getZ() + 0.5), Direction.UP, best, false);
            mc.interactionManager.interactBlock(p, hand, hit);
            p.swingHand(hand);
        }
        if (prev >= 0) InventoryUtil.select(p, prev);
    }
}
