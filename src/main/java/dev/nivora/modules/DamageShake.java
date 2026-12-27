package dev.nivora.modules;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;

public final class DamageShake extends Module {
    public static DamageShake I;
    public final Setting<Double> power = slider("Сила %", 60, 0, 200);

    public DamageShake() { super("Тряска от урона", Category.VISUAL); I = this; }
}
