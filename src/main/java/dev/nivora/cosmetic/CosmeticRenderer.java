package dev.nivora.cosmetic;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.Identifier;

public final class CosmeticRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final RenderLayer LAYER =
            RenderLayers.entityCutoutNoCull(Identifier.of("nivora", "textures/white.png"));
    private static final int GLOW = 0xF000F0;
    private static final int[][] FACES = {{0, 2, 6, 4}, {1, 5, 7, 3}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 1, 3, 2}, {4, 6, 7, 5}};
    private static final float[][] NORMALS = {{-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}};

    private final Cosmetic hat, scarf, backpack;
    private final Garland garland;

    public CosmeticRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context,
                            Cosmetic hat, Cosmetic scarf, Cosmetic backpack, Garland garland) {
        super(context);
        this.hat = hat; this.scarf = scarf; this.backpack = backpack; this.garland = garland;
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        var player = MinecraftClient.getInstance().player;
        if (player == null || state.id != player.getId() || state.invisible) return;
        boolean bareHead = player.getEquippedStack(EquipmentSlot.HEAD).isEmpty();
        boolean bareChest = player.getEquippedStack(EquipmentSlot.CHEST).isEmpty();
        PlayerEntityModel model = getContextModel();

        if (hat.enabled && bareHead) {
            int c = hat.tint.get();
            matrices.push();
            model.getRootPart().applyTransform(matrices);
            model.head.applyTransform(matrices);
            queue.submitCustom(matrices, LAYER, (e, v) -> {
                box(v, e, -4.75f, -9, -4.75f, 4.75f, -6.25f, 4.75f, 0xFFF4F7FA, light);
                box(v, e, -4.3f, -10.5f, -4.3f, 4.3f, -9, 4.3f, c, light);
                box(v, e, -3, -11.5f, -3, 3, -10.5f, 3, c, light);
                box(v, e, -1.5f, -14, -1.5f, 1.5f, -11.5f, 1.5f, 0xFFF4F7FA, light);
            });
            matrices.pop();
        }

        matrices.push();
        model.getRootPart().applyTransform(matrices);
        model.body.applyTransform(matrices);
        boolean drawScarf = scarf.enabled, drawPack = backpack.enabled && bareChest, lights = garland.enabled;
        int sc = scarf.tint.get(), bp = backpack.tint.get();
        float sway = (float) Math.sin(System.currentTimeMillis() / 400.0) * 0.15f - limbDistance;
        queue.submitCustom(matrices, LAYER, (e, v) -> {
            if (drawScarf) {
                box(v, e, -4.6f, -0.6f, -3.1f, 4.6f, 2.2f, -2.3f, sc, light);
                box(v, e, -4.6f, -0.6f, 2.3f, 4.6f, 2.2f, 3.1f, sc, light);
                box(v, e, 1, 2.2f, -3.1f + sway, 3.2f, 6, -2.45f + sway, sc, light);
                box(v, e, 1, 6, -3.1f + sway, 3.2f, 7, -2.45f + sway, 0xFFF4F7FA, light);
            }
            if (drawPack) {
                box(v, e, -3.5f, 2.4f, 2.3f, 3.5f, 10.5f, 5.5f, bp, light);
                box(v, e, -2.5f, 6, 5.5f, 2.5f, 9.5f, 6.5f, 0xFF3A2A22, light);
                box(v, e, -3.2f, 0, -2.45f, -2.2f, 9, -2.3f, 0xFF3A2A22, light);
                box(v, e, 2.2f, 0, -2.45f, 3.2f, 9, -2.3f, 0xFF3A2A22, light);
            }
            if (lights) for (int i = 0; i < 8; i++) {
                float x = -3.6f + i, y = 2 + i * 1.15f;
                box(v, e, x - 0.45f, y - 0.45f, -3.7f, x + 0.45f, y + 0.45f, -3.2f, garland.bulb(i), GLOW);
                if (i < 7) box(v, e, x + 0.45f, y + 0.4f, -3.35f, x + 0.6f, y + 0.8f, -3.2f, 0xFF24402A, light);
            }
        });
        matrices.pop();
    }

    /** Коробка в пикселях модели (1/16 блока). */
    private static void box(VertexConsumer v, MatrixStack.Entry e, float x1, float y1, float z1,
                            float x2, float y2, float z2, int color, int light) {
        for (int f = 0; f < 6; f++) {
            float[] n = NORMALS[f];
            for (int i : FACES[f]) {
                v.vertex(e, ((i & 1) == 0 ? x1 : x2) / 16f, ((i & 2) == 0 ? y1 : y2) / 16f, ((i & 4) == 0 ? z1 : z2) / 16f)
                        .color(color).texture(0.5f, 0.5f).overlay(OverlayTexture.DEFAULT_UV)
                        .light(light).normal(e, n[0], n[1], n[2]);
            }
        }
    }
}
