package dev.nivora.modules;

import dev.nivora.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class BlockOverlay extends WorldModule {
    private final Setting<Integer> tint = color("Цвет", 0xFF9FD8FF);
    private final Setting<Boolean> fill = toggle("Заливка", true);
    private final Setting<Double> width = slider("Толщина", 3, 1, 6);

    public BlockOverlay() { super("Блок-оверлей"); }

    @Override
    protected void draw(MinecraftClient mc, float delta) {
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        VoxelShape shape = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return;
        float w = width.get().floatValue();
        DrawStyle style = fill.get()
                ? DrawStyle.filledAndStroked(tint.get(), w, alpha(tint.get(), 0.25f))
                : DrawStyle.stroked(tint.get(), w);
        GizmoDrawing.box(shape.getBoundingBox().offset(pos).expand(0.003), style);
    }
}
