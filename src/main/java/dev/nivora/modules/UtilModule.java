package dev.nivora.modules;

import dev.nivora.core.Module;
import net.minecraft.client.MinecraftClient;

public abstract class UtilModule extends Module {
    protected UtilModule(String name) { super(name, Category.UTILS); }
    public abstract void tick(MinecraftClient mc);
}
