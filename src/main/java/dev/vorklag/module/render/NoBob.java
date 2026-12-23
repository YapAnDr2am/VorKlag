package dev.vorklag.module.render;

import dev.vorklag.module.Category;
import dev.vorklag.module.Module;

public class NoBob extends Module {
    private boolean orig = true;

    public NoBob() {
        super("No Bob", Category.RENDER);
    }

    @Override
    public void onEnable() {
        orig = mc.options.getBobView().getValue();
        mc.options.getBobView().setValue(false);
    }

    @Override
    public void onDisable() {
        mc.options.getBobView().setValue(orig);
    }

    @Override
    public void onTick() {
        if (mc.options.getBobView().getValue()) mc.options.getBobView().setValue(false);
    }
}
