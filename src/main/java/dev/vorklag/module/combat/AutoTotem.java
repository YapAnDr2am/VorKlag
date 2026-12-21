package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {
    public final Setting.Num health = add(new Setting.Num("Health (0 = always)", 0, 0, 20, 1));
    public final Setting.Num delay = add(new Setting.Num("Delay", 1, 0, 10, 1));
    private int timer;

    public AutoTotem() {
        super("AutoTotem", Category.COMBAT);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.currentScreen != null || mc.interactionManager == null) return;
        if (p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        if (health.i() > 0 && p.getHealth() > health.i()) return;
        if (--timer > 0) return;
        int slot = InventoryUtil.findAny(p, Items.TOTEM_OF_UNDYING);
        if (slot < 0) return;
        timer = delay.i();
        // button 40 = swap with the off-hand slot
        mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, InventoryUtil.toHandlerSlot(slot), 40, SlotActionType.SWAP, p);
    }
}
