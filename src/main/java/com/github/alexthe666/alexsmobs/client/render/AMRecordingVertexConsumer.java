package com.github.alexthe666.alexsmobs.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;

/**
 * Records vertex calls made through the legacy immediate-mode path so they can be replayed into the
 * deferred 26.4 {@link net.minecraft.client.renderer.SubmitNodeCollector}. Positions and normals
 * arrive already transformed by the pose stack, so replay uses the recorded absolute values.
 */
final class AMRecordingVertexConsumer implements VertexConsumer {

    private static final int VERTEX = 0;
    private static final int RGBA = 1;
    private static final int COLOR = 2;
    private static final int UV = 3;
    private static final int UV1 = 4;
    private static final int UV2 = 5;
    private static final int UV3 = 6;
    private static final int NORMAL = 7;
    private static final int LINE_WIDTH = 8;

    private record Op(int type, float a, float b, float c, float d) {
    }

    private final List<Op> ops = new ArrayList<>();

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.ops.add(new Op(VERTEX, x, y, z, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        this.ops.add(new Op(RGBA, r, g, b, a));
        return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
        this.ops.add(new Op(COLOR, color, 0.0F, 0.0F, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.ops.add(new Op(UV, u, v, 0.0F, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        this.ops.add(new Op(UV1, u, v, 0.0F, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        this.ops.add(new Op(UV2, u, v, 0.0F, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setUv3(float u, float v) {
        this.ops.add(new Op(UV3, u, v, 0.0F, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        this.ops.add(new Op(NORMAL, x, y, z, 0.0F));
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
        this.ops.add(new Op(LINE_WIDTH, width, 0.0F, 0.0F, 0.0F));
        return this;
    }

    boolean isEmpty() {
        return this.ops.isEmpty();
    }

    void replay(VertexConsumer out) {
        for (Op op : this.ops) {
            switch (op.type()) {
                case VERTEX -> out.addVertex(op.a(), op.b(), op.c());
                case RGBA -> out.setColor((int) op.a(), (int) op.b(), (int) op.c(), (int) op.d());
                case COLOR -> out.setColor((int) op.a());
                case UV -> out.setUv(op.a(), op.b());
                case UV1 -> out.setUv1((int) op.a(), (int) op.b());
                case UV2 -> out.setUv2((int) op.a(), (int) op.b());
                case UV3 -> out.setUv3(op.a(), op.b());
                case NORMAL -> out.setNormal(op.a(), op.b(), op.c());
                case LINE_WIDTH -> out.setLineWidth(op.a());
                default -> {
                }
            }
        }
    }
}
