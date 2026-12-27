package dev.nivora.modules;

import dev.nivora.core.Module;
import dev.nivora.core.Setting;
import net.minecraft.client.gui.DrawContext;

public final class Crosshair extends Module {
    private final Setting<String> shape = list("Форма", "Крест", "Точка", "Рамка");
    private final Setting<Double> size = slider("Размер", 4, 1, 12);
    private final Setting<Double> gap = slider("Зазор", 2, 0, 8);
    private final Setting<Integer> tint = color("Цвет", 0xFF9FD8FF);

    public Crosshair() { super("Прицел", Category.VISUAL); }

    public void draw(DrawContext ctx) {
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
        int s = size.get().intValue(), g = gap.get().intValue(), c = tint.get();
        switch (shape.get()) {
            case "Точка" -> ctx.fill(x - s / 3 - 1, y - s / 3 - 1, x + s / 3 + 1, y + s / 3 + 1, c);
            case "Рамка" -> {
                int r = s + g;
                ctx.fill(x - r, y - r, x + r + 1, y - r + 1, c);
                ctx.fill(x - r, y + r, x + r + 1, y + r + 1, c);
                ctx.fill(x - r, y - r + 1, x - r + 1, y + r, c);
                ctx.fill(x + r, y - r + 1, x + r + 1, y + r, c);
            }
            default -> {
                ctx.fill(x - g - s, y, x - g, y + 1, c);
                ctx.fill(x + g + 1, y, x + g + s + 1, y + 1, c);
                ctx.fill(x, y - g - s, x + 1, y - g, c);
                ctx.fill(x, y + g + 1, x + 1, y + g + s + 1, c);
            }
        }
    }
}
