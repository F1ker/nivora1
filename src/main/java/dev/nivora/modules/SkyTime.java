package dev.nivora.modules;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;

public final class SkyTime extends Module {
    public static SkyTime I;
    public final Setting<Boolean> paint = toggle("Цвет неба", true);
    public final Setting<Integer> sky = color("Цвет", 0xFF6B5CFF);
    public final Setting<Boolean> custom = toggle("Своё время", true);
    private final Setting<Double> hour = slider("Час", 0, 0, 23);

    public SkyTime() { super("Небо и время", Category.VISUAL); enabled = false; I = this; }

    public long timeOfDay() { return (hour.get().longValue() + 18) % 24 * 1000; }
}
