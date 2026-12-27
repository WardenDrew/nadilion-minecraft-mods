package com.haskellfam.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

// Project all matches into one HUD batch so terrain depth and world shaders cannot hide the pulse.
record OreHighlights(ScreenRectangle bounds, Matrix4fc projection, Vec3 eye, List<BlockPos> positions, int alpha)
        implements GuiElementRenderState {
    // Corner bits are X=1, Y=2, Z=4. Each face winds outwards.
    private static final int[][] FACES = {
            {0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4},
            {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}
    };

    static void draw(GuiGraphicsExtractor graphics, Camera camera, List<BlockPos> positions, int alpha) {
        var screen = new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight());
        graphics.guiRenderState.addGuiElement(new OreHighlights(screen,
                camera.getViewRotationProjectionMatrix(new Matrix4f()), camera.position(), List.copyOf(positions), alpha));
    }

    @Override
    public RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }

    @Override
    public ScreenRectangle scissorArea() {
        return bounds;
    }

    @Override
    public void buildVertices(VertexConsumer vertices) {
        Vector4f[] corners = new Vector4f[8];
        for (int i = 0; i < corners.length; i++) {
            corners[i] = new Vector4f();
        }
        for (BlockPos pos : positions) {
            float x = (float) (pos.getX() - eye.x);
            float y = (float) (pos.getY() - eye.y);
            float z = (float) (pos.getZ() - eye.z);
            if (!projection.testAab(x, y, z, x + 1, y + 1, z + 1)) {
                continue;
            }
            for (int i = 0; i < corners.length; i++) {
                Vector4f p = projection.transform(x + (i & 1), y + ((i >> 1) & 1), z + (i >> 2), 1, corners[i]);
                if (p.w > Camera.PROJECTION_Z_NEAR) {
                    p.x = (1 + p.x / p.w) * bounds.width() * 0.5F;
                    p.y = (1 - p.y / p.w) * bounds.height() * 0.5F;
                }
            }
            for (int[] face : FACES) {
                drawFace(vertices, corners[face[0]], corners[face[1]], corners[face[2]], corners[face[3]]);
            }
        }
    }

    private void drawFace(VertexConsumer out, Vector4f a, Vector4f b, Vector4f c, Vector4f d) {
        // Ignore faces crossing the camera and back faces, which would double the tint.
        if (Math.min(Math.min(a.w, b.w), Math.min(c.w, d.w)) <= Camera.PROJECTION_Z_NEAR
                || (b.x - a.x) * (c.y - a.y) >= (b.y - a.y) * (c.x - a.x)) {
            return;
        }
        int fill = (alpha / 5) << 24 | 0x04EBFF;
        out.addVertex(a.x, a.y, 0).setColor(fill);
        out.addVertex(b.x, b.y, 0).setColor(fill);
        out.addVertex(c.x, c.y, 0).setColor(fill);
        out.addVertex(d.x, d.y, 0).setColor(fill);
        edge(out, a, b);
        edge(out, b, c);
        edge(out, c, d);
        edge(out, d, a);
    }

    private void edge(VertexConsumer out, Vector4f a, Vector4f b) {
        float dx = b.x - a.x;
        float dy = b.y - a.y;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length < 0.01F) {
            return;
        }
        float nx = -dy * 0.5F / length;
        float ny = dx * 0.5F / length;
        int stroke = alpha << 24 | 0x63FFF9;
        out.addVertex(a.x + nx, a.y + ny, 0).setColor(stroke);
        out.addVertex(b.x + nx, b.y + ny, 0).setColor(stroke);
        out.addVertex(b.x - nx, b.y - ny, 0).setColor(stroke);
        out.addVertex(a.x - nx, a.y - ny, 0).setColor(stroke);
    }
}
