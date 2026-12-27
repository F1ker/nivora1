package dev.nivora.modules;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;

public final class Zoom extends Module {
    public static Zoom I;
    private final Setting<Integer> hold = key("Клавиша", 67);
    private final Setting<Double> power = slider("Кратность", 4, 2, 10);
    private float current = 1;
    private long last = System.nanoTime();

    public Zoom() { super("Зум", Category.VISUAL); I = this; }

    public float apply(float fov) {
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean down = enabled && mc.currentScreen == null && hold.get() >= 0
                && InputUtil.isKeyPressed(mc.getWindow(), hold.get());
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 0.05f);
        last = now;
        current += ((down ? power.get().floatValue() : 1f) - current) * Math.min(1, dt * 12);
        return fov / current;
    }
}
