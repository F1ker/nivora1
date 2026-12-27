package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import java.util.ArrayList;
import java.util.List;

public final class JumpCircles extends WorldModule {
    private static final class Ring {
        final Vec3d pos;
        int age;
        Ring(Vec3d pos) { this.pos = pos; }
    }

    private final Setting<Double> radius = slider("Радиус", 2, 1, 4);
    private final Setting<Integer> tint = color("Цвет", 0xFF9FD8FF);
    private final List<Ring> rings = new ArrayList<>();
    private Vec3d ground;

    public JumpCircles() { super("Круги прыжка"); }

    @Override
    protected void update(MinecraftClient mc) {
        rings.removeIf(r -> ++r.age > 16);
        if (mc.player.isOnGround()) ground = mc.player.getEntityPos();
        else if (ground != null) {
            if (mc.player.getVelocity().y > 0) rings.add(new Ring(ground.add(0, 0.05, 0)));
            ground = null;
        }
    }

    @Override
    protected void clear() { rings.clear(); ground = null; }

    @Override
    protected void draw(MinecraftClient mc, float delta) {
        for (Ring ring : rings) {
            float t = Math.min(1, (ring.age + delta) / 16f);
            double r = radius.get() * (1 - (1 - t) * (1 - t));
            Vec3d prev = ring.pos.add(r, 0, 0);
            for (int i = 1; i <= 40; i++) {
                double a = Math.PI * 2 * i / 40;
                Vec3d next = ring.pos.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                GizmoDrawing.line(prev, next, alpha(tint.get(), 1 - t), 3f);
                prev = next;
            }
        }
    }
}
