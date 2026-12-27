package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public final class CopyCoords extends UtilModule {
    private final Setting<Integer> press = key("Клавиша", 74);
    private boolean held;

    public CopyCoords() { super("Копировать координаты"); }

    @Override
    public void tick(MinecraftClient mc) {
        boolean down = press.get() >= 0 && InputUtil.isKeyPressed(mc.getWindow(), press.get());
        if (down && !held && enabled && mc.player != null && mc.currentScreen == null) {
            var pos = mc.player.getBlockPos();
            mc.keyboard.setClipboard(pos.getX() + " " + pos.getY() + " " + pos.getZ());
            mc.player.sendMessage(Text.literal("Координаты скопированы"), true);
        }
        held = down;
    }
}
