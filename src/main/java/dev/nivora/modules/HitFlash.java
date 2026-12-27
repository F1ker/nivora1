package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.Entity;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class HitFlash extends WorldModule {
    private final Setting<Integer> tint = color("Цвет", 0xFFFF6B8A);
    private Entity target;
    private int age;

    public HitFlash() { super("Подсветка удара"); }

    public void hit(Entity entity) { target = entity; age = 0; }

    @Override
    protected void update(MinecraftClient mc) {
        if (target != null && (++age > 10 || target.isRemoved())) target = null;
    }

    @Override
    protected void clear() { target = null; }

    @Override
    protected void draw(MinecraftClient mc, float delta) {
        if (target == null) return;
        float fade = 1 - (age + delta) / 11f;
        var box = target.getBoundingBox().offset(target.getLerpedPos(delta).subtract(target.getEntityPos()));
        GizmoDrawing.box(box, DrawStyle.filledAndStroked(alpha(tint.get(), fade), 3f, alpha(tint.get(), fade * 0.35f)));
    }
}
