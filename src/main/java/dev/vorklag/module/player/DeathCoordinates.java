package dev.vorklag.module.player;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;
import dev.vorklag.setting.Setting;
import dev.vorklag.util.WaypointStore;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

/** Writes where you died into the chat (only you see it) and saves a "Death" waypoint. */
public class DeathCoordinates extends Module {
    public final Setting.Bool waypoint = add(new Setting.Bool("Add Waypoint", true));
    private boolean recorded;

    public DeathCoordinates() {
        super("Death Coordinates", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        if (p.getHealth() <= 0f) {
            if (recorded) return;
            recorded = true;
            int x = (int) Math.floor(p.getX()), y = (int) Math.floor(p.getY()), z = (int) Math.floor(p.getZ());
            mc.inGameHud.getChatHud().addMessage(Text.literal("[VorKlag] You died at " + x + " " + y + " " + z));
            if (waypoint.value) WaypointStore.add("Death", p.getX(), p.getY(), p.getZ());
        } else {
            recorded = false;
        }
    }
}
