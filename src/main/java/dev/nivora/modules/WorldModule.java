package dev.nivora.modules;

import dev.nivora.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public abstract class WorldModule extends Module {
    private ClientWorld world;

    protected WorldModule(String name) { super(name, Category.VISUAL); }

    public final void tick(MinecraftClient mc) {
        if (!enabled || mc.world == null || mc.player == null) { clear(); return; }
        if (mc.world != world) { clear(); world = mc.world; }
        if (!mc.isPaused()) update(mc);
    }

    public final void render(MinecraftClient mc) {
        if (enabled && mc.player != null && mc.world != null && mc.world == world)
            draw(mc, mc.getRenderTickCounter().getTickProgress(false));
    }

    protected void update(MinecraftClient mc) {}
    protected void clear() {}
    protected abstract void draw(MinecraftClient mc, float delta);

    protected static int alpha(int color, float a) {
        return (int) (Math.clamp(a, 0f, 1f) * 255) << 24 | color & 0xFFFFFF;
    }
}
