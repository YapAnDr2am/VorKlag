package dev.vorklag.module.render;

import dev.vorklag.gui.Gfx;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.Projection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** "Xray": outlines ores around you through walls (the terrain itself is not hidden). */
public class Xray extends Module {
    private static final String[] NAMES = {"Coal", "Iron", "Gold", "Diamond", "Emerald", "Lapis", "Redstone", "Copper", "Ancient Debris", "Quartz"};
    private static final int[] COLORS = {0xFF5A5A5A, 0xFFD9A37A, 0xFFFFD84D, 0xFF4DE8FF, 0xFF3DDC84, 0xFF4D6BFF, 0xFFFF4D4D, 0xFFE0825A, 0xFFB06C4D, 0xFFF5F0E6};

    private static final class Hit {
        BlockPos pos;
        int color;
    }

    public final Setting.Num range = add(new Setting.Num("Range", 14, 6, 24, 1));
    private final Setting.Bool[] groups = new Setting.Bool[NAMES.length];
    private final Map<Block, Integer> lookup = new HashMap<>();
    private final List<Hit> found = new ArrayList<>();
    private int timer;

    public Xray() {
        super("Xray", Category.RENDER);
        for (int i = 0; i < NAMES.length; i++) groups[i] = add(new Setting.Bool(NAMES[i], i != 0));
    }

    private void buildLookup() {
        if (!lookup.isEmpty()) return;
        for (Block b : Registries.BLOCK) {
            var s = b.getDefaultState();
            int g = -1;
            if (s.isIn(BlockTags.COAL_ORES)) g = 0;
            else if (s.isIn(BlockTags.IRON_ORES)) g = 1;
            else if (s.isIn(BlockTags.GOLD_ORES) || b == Blocks.NETHER_GOLD_ORE) g = 2;
            else if (s.isIn(BlockTags.DIAMOND_ORES)) g = 3;
            else if (s.isIn(BlockTags.EMERALD_ORES)) g = 4;
            else if (s.isIn(BlockTags.LAPIS_ORES)) g = 5;
            else if (s.isIn(BlockTags.REDSTONE_ORES)) g = 6;
            else if (s.isIn(BlockTags.COPPER_ORES)) g = 7;
            else if (b == Blocks.ANCIENT_DEBRIS) g = 8;
            else if (b == Blocks.NETHER_QUARTZ_ORE) g = 9;
            if (g >= 0) lookup.put(b, g);
        }
    }

    @Override
    public void onEnable() {
        buildLookup();
        timer = 0;
    }

    @Override
    public void onDisable() {
        found.clear();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || --timer > 0) return;
        timer = 20;
        buildLookup();
        List<Hit> list = new ArrayList<>();
        BlockPos base = mc.player.getBlockPos();
        int r = range.i();
        int top = mc.world.getBottomY() + mc.world.getHeight() - 1;
        for (int y = Math.max(mc.world.getBottomY(), base.getY() - r); y <= Math.min(top, base.getY() + r); y++) {
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = new BlockPos(base.getX() + x, y, base.getZ() + z);
                    Integer g = lookup.get(mc.world.getBlockState(pos).getBlock());
                    if (g == null || !groups[g].value) continue;
                    Hit h = new Hit();
                    h.pos = pos;
                    h.color = COLORS[g];
                    list.add(h);
                    if (list.size() >= 400) break;
                }
            }
        }
        found.clear();
        found.addAll(list);
    }

    @Override
    public void onOverlay(DrawContext ctx, Projection pr) {
        for (Hit h : found) {
            float[] r = pr.rect(new Box(h.pos).contract(0.05));
            if (r == null) continue;
            Gfx.border(ctx, Math.round(r[0]), Math.round(r[1]), Math.max(2, Math.round(r[2] - r[0])), Math.max(2, Math.round(r[3] - r[1])), h.color);
        }
    }
}
