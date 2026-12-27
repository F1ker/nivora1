package dev.nivora.modules;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;

public final class Theme extends Module {
    public final Setting<String> current = list("Тема", "Лёд", "Аврора", "Уголь");

    public Theme() { super("gui", Category.UTILS); }

    private int pick(int ice, int aurora, int coal) {
        return switch (current.get()) { case "Аврора" -> aurora; case "Уголь" -> coal; default -> ice; };
    }
    public int panel() { return pick(0xF0101C2E, 0xF01C1233, 0xF0181818); }
    public int row() { return pick(0xFF1B2D47, 0xFF2D1F4D, 0xFF2A2A2A); }
    public int accent() { return pick(0xFF9FD8FF, 0xFF7CF2C4, 0xFFFFB454); }

    public void next() {
        current.set(current.options.get((current.options.indexOf(current.get()) + 1) % current.options.size()));
    }
}
