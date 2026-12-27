package dev.nivora.modules;

import dev.nivora.core.Module;
import net.minecraft.client.MinecraftClient;

public final class AutoSprint extends Module {
    private boolean holding;

    public AutoSprint() { super("Авто-спринт", Category.UTILS); enabled = false; }

    public void tick(MinecraftClient mc) {
        boolean want = enabled && mc.player != null && mc.currentScreen == null
                && !mc.options.getSprintToggled().getValue();
        if (want) mc.options.sprintKey.setPressed(true);
        else if (holding) mc.options.sprintKey.setPressed(false);
        holding = want;
    }
}
