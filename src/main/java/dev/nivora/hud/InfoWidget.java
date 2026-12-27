package dev.nivora.hud;

import dev.nivora.modules.Theme;
import dev.nivora.core.Setting;
import dev.nivora.ui.Logo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.world.World;

public final class InfoWidget extends Widget {
    private final Setting<Integer> accent = color("Акцент", 0xFF9FD8FF);
    private final Setting<Boolean> fps = toggle("FPS", true);
    private final Setting<Boolean> ping = toggle("Пинг", true);
    private final Setting<Boolean> coords = toggle("Координаты", true);
    private int row, max;

    public InfoWidget(Theme theme) { super("Инфо-панель", theme, 0.01, 0.02); }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int left, int top, boolean preview) {
        row = top;
        max = 0;
        line(ctx, mc, left, "Nivora", true);
        if (fps.get()) line(ctx, mc, left, "FPS " + mc.getCurrentFps(), false);
        if (ping.get() && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) line(ctx, mc, left, "Пинг " + entry.getLatency() + " мс", false);
        }
        if (coords.get()) {
            double x = mc.player.getX(), h = mc.player.getY(), z = mc.player.getZ();
            line(ctx, mc, left, String.format("XYZ %.1f %.1f %.1f", x, h, z), false);
            if (mc.world.getRegistryKey() == World.OVERWORLD)
                line(ctx, mc, left, String.format("Ад %.1f %.1f", x / 8, z / 8), false);
            else if (mc.world.getRegistryKey() == World.NETHER)
                line(ctx, mc, left, String.format("Верхний мир %.1f %.1f", x * 8, z * 8), false);
        }
        w = max;
        h = row - top - 2;
    }

    private void line(DrawContext ctx, MinecraftClient mc, int x, String text, boolean logo) {
        int pad = logo ? 16 : 6;
        int width = mc.textRenderer.getWidth(text) + pad + 6;
        panel(ctx, x, row, width, 15, accent.get());
        if (logo) Logo.draw(ctx, x + 4, row + 2, accent.get());
        ctx.drawTextWithShadow(mc.textRenderer, text, x + pad, row + 4, 0xFFF2F8FF);
        max = Math.max(max, width);
        row += 17;
    }
}
