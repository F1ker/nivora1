package dev.nivora.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class DeathPoint extends UtilModule {
    private boolean dead;

    public DeathPoint() { super("Точка смерти"); }

    @Override
    public void tick(MinecraftClient mc) {
        boolean now = mc.player != null && mc.player.isDead();
        if (now && !dead && enabled) {
            var pos = mc.player.getBlockPos();
            mc.player.sendMessage(Text.literal("[Nivora] Вы погибли: " + pos.getX() + " " + pos.getY() + " " + pos.getZ()), false);
        }
        dead = now;
    }
}
