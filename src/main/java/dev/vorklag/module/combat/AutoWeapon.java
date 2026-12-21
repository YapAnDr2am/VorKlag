package dev.vorklag.module.combat;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.module.player.AutoEat;
import dev.vorklag.util.InventoryUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;

public class AutoWeapon extends Module {
    public static AutoWeapon INSTANCE;
    public final Setting.Mode prefer = add(new Setting.Mode("Prefer", 0, "Sword", "Axe"));

    public AutoWeapon() {
        super("AutoWeapon", Category.COMBAT);
        INSTANCE = this;
    }

    /** Called right before a hit: selects the best weapon in the hotbar. */
    public static void apply(ClientPlayerEntity p) {
        AutoWeapon aw = INSTANCE;
        if (aw == null || !aw.enabled || p.isUsingItem() || AutoEat.eating()) return;
        int best = -1;
        int bestScore = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            int score = -1;
            boolean axeFirst = aw.prefer.index == 1;
            if (s.isIn(ItemTags.SWORDS)) score = (axeFirst ? 1000 : 2000) + s.getMaxDamage();
            else if (s.isIn(ItemTags.AXES)) score = (axeFirst ? 2000 : 1000) + s.getMaxDamage();
            if (score > bestScore) {
                bestScore = score;
                best = i;
            }
        }
        if (best >= 0) InventoryUtil.select(p, best);
    }
}
