package dev.nivora.cosmetic;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;

public final class Cosmetic extends Module {
    public final Setting<Integer> tint;

    public Cosmetic(String name, int defaultColor) {
        super(name, Category.COSMETIC);
        tint = color("Цвет", defaultColor);
        enabled = false;
    }
}
