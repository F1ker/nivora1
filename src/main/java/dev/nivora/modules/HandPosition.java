package dev.nivora.modules;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;

public final class HandPosition extends Module {
    public static HandPosition I;
    public final Setting<Double> x = slider("В стороны", 0, -10, 10);
    public final Setting<Double> y = slider("Высота", 0, -10, 10);
    public final Setting<Double> z = slider("Глубина", 0, -10, 10);

    public HandPosition() { super("Положение рук", Category.VISUAL); I = this; }
}
