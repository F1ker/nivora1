package dev.nivora.hud;

import dev.nivora.core.Module;
import dev.nivora.modules.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import java.util.List;

public final class BindsWidget extends Widget {
    private final List<Module> modules;

    public BindsWidget(Theme theme, List<Module> modules) {
        super("Активные бинды", theme, 0.8, 0.02);
        this.modules = modules;
    }

    @Override
    protected void draw(DrawContext ctx, MinecraftClient mc, int x, int y, boolean preview) {
        List<String> rows = modules.stream()
                .filter(m -> m.enabled && m.bind.get() >= 0)
                .map(m -> m.name + " [" + InputUtil.Type.KEYSYM.createFromCode(m.bind.get()).getLocalizedText().getString() + "]")
                .toList();
        if (!rows.isEmpty() || preview) listPanel(ctx, mc, x, y, "Бинды", rows);
    }
}
