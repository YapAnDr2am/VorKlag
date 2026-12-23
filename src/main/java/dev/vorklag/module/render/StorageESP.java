package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

/** Chests, barrels, shulkers and ender chests through walls. */
public class StorageESP extends Module {
    private static final class Hit {
        BlockPos pos;
        int color;
    }

    public final Setting.Num range = add(new Setting.Num("Range", 64, 16, 160, 8));
    public final Setting.Bool chests = add(new Setting.Bool("Chests", true));
    public final Setting.Bool ender = add(new Setting.Bool("Ender Chests", true));
    public final Setting.Bool barrels = add(new Setting.Bool("Barrels", true));
    public final Setting.Bool shulkers = add(new Setting.Bool("Shulkers", true));
    private final List<Hit> found = new ArrayList<>();
    private int timer;

    public StorageESP() {
        super("Storage ESP", Category.RENDER);
    }

    @Override
    public void onDisable() {
        found.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || --timer > 0) return;
        timer = 10;
        List<Hit> list = new ArrayList<>();
        ChunkPos pc = mc.player.getChunkPos();
        int cr = (int) Math.ceil(range.value / 16.0) + 1;
        for (int dx = -cr; dx <= cr; dx++) {
            for (int dz = -cr; dz <= cr; dz++) {
                WorldChunk ch = mc.world.getChunkManager().getWorldChunk(pc.x + dx, pc.z + dz);
                if (ch == null) continue;
                for (BlockEntity be : ch.getBlockEntities().values()) {
                    int col;
                    if (be instanceof TrappedChestBlockEntity) col = chests.value ? 0xFFFF4D4D : 0;
                    else if (be instanceof ChestBlockEntity) col = chests.value ? 0xFFFFA630 : 0;
                    else if (be instanceof EnderChestBlockEntity) col = ender.value ? 0xFFB06CFF : 0;
                    else if (be instanceof BarrelBlockEntity) col = barrels.value ? 0xFFC98A4B : 0;
                    else if (be instanceof ShulkerBoxBlockEntity) col = shulkers.value ? 0xFFFF7FD0 : 0;
                    else col = 0;
                    if (col == 0) continue;
                    BlockPos bp = be.getPos();
                    if (bp.toCenterPos().distanceTo(mc.player.getEyePos()) > range.value) continue;
                    Hit h = new Hit();
                    h.pos = bp;
                    h.color = col;
                    list.add(h);
                }
            }
        }
        found.clear();
        found.addAll(list);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        int n = 0;
        for (Hit h : found) {
            if (n++ > 150) break;
            pr.box3(ctx, new Box(h.pos).contract(0.04), h.color, 1);
        }
    }
}
