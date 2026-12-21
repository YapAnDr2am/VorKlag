package dev.vorklag.module.player;

import dev.vorklag.mixin.MinecraftClientAccessor;
import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import net.minecraft.item.BlockItem;

public class FastPlace extends Module {
    public final Setting.Bool onlyBlocks = add(new Setting.Bool("Only Blocks", true));

    public FastPlace() {
        super("FastPlace", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (onlyBlocks.value && !(mc.player.getMainHandStack().getItem() instanceof BlockItem)) return;
        Object client = mc;
        if (client instanceof MinecraftClientAccessor acc) acc.vorklag$setItemUseCooldown(0);
    }
}
