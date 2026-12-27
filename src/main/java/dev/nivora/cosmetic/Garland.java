package dev.nivora.cosmetic;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;

public final class Garland extends Module {
    private final Setting<String> palette = list("Палитра", "Разноцветная", "Тёплая");
    private final Setting<Double> speed = slider("Скорость", 3, 1, 10);

    public Garland() { super("Гирлянда", Category.COSMETIC); enabled = false; }

    public int bulb(int index) {
        long step = (long) (System.currentTimeMillis() * speed.get() / 1500);
        if (palette.get().equals("Тёплая")) return (step + index) % 2 == 0 ? 0xFFFFD27A : 0xFF8A6A30;
        int[] colors = {0xFFFF5468, 0xFFFFD24A, 0xFF5CE08A, 0xFF5AB8FF};
        return colors[(int) ((step + index) % colors.length)];
    }
}
