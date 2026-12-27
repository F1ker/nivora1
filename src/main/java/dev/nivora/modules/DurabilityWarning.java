package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import java.util.EnumSet;

public final class DurabilityWarning extends UtilModule {
    private final Setting<Double> limit = slider("Порог %", 10, 3, 30);
    private final EnumSet<EquipmentSlot> warned = EnumSet.noneOf(EquipmentSlot.class);

    public DurabilityWarning() { super("Износ предметов"); }

    @Override
    public void tick(MinecraftClient mc) {
        if (!enabled || mc.player == null) { warned.clear(); return; }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            boolean low = stack.isDamageable()
                    && (stack.getMaxDamage() - stack.getDamage()) * 100.0 / stack.getMaxDamage() <= limit.get();
            if (!low) warned.remove(slot);
            else if (warned.add(slot))
                mc.player.sendMessage(Text.literal("Скоро сломается: " + stack.getName().getString()), true);
        }
    }
}
