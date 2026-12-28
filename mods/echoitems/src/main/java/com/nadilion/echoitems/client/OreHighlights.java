package com.nadilion.echoitems.client;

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
record OreHighlights(ScreenRectangle bounds, Matrix4fc projection, Vec3 eye, List<OrePulse.Highlight> highlights,
        float fade)
        implements GuiElementRenderState {
    // Corner bits are X=1, Y=2, Z=4. Each face winds outwards.
    private static final int[][] FACES = {
            {0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4},
            {2, 6, 7, 3}, {0, 2, 3, 1}, {4, 5, 7, 6}
    };

    static void draw(GuiGraphicsExtractor graphics, Camera camera, List<OrePulse.Highlight> highlights,
            float fade) {
        var screen = new ScreenRectangle(0, 0, graphics.guiWidth(), graphics.guiHeight());
        graphics.guiRenderState.addGuiElement(new OreHighlights(screen,
                camera.getViewRotationProjectionMatrix(new Matrix4f()), camera.position(), highlights, fade));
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
        Vector4f[] inset = {new Vector4f(), new Vector4f(), new Vector4f(), new Vector4f()};
        for (var ore : highlights) {
            int alpha = Math.round(ore.alpha() * fade);
            if (alpha == 0) {
                continue;
            }
            BlockPos pos = ore.pos();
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
                drawFace(vertices, corners, face, inset, alpha);
            }
        }
    }

    private static void drawFace(VertexConsumer out, Vector4f[] corners, int[] face, Vector4f[] inset, int alpha) {
        Vector4f a = corners[face[0]], b = corners[face[1]], c = corners[face[2]], d = corners[face[3]];
        // Ignore faces crossing the camera and back faces, which would double the tint.
        if (Math.min(Math.min(a.w, b.w), Math.min(c.w, d.w)) <= Camera.PROJECTION_Z_NEAR
                || (b.x - a.x) * (c.y - a.y) >= (b.y - a.y) * (c.x - a.x)) {
            return;
        }
        // Feather each face from a solid core to zero opacity at the projected block boundary.
        float cx = (a.x + b.x + c.x + d.x) * 0.25F;
        float cy = (a.y + b.y + c.y + d.y) * 0.25F;
        int cyan = 0x04EBFF;
        int fill = alpha << 24 | cyan;
        for (int i = 0; i < 4; i++) {
            Vector4f p = corners[face[i]];
            inset[i].set(p.x + (cx - p.x) * 0.35F, p.y + (cy - p.y) * 0.35F, 0, 1);
            out.addVertex(inset[i].x, inset[i].y, 0).setColor(fill);
        }
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            Vector4f start = corners[face[i]], end = corners[face[j]];
            out.addVertex(start.x, start.y, 0).setColor(cyan);
            out.addVertex(end.x, end.y, 0).setColor(cyan);
            out.addVertex(inset[j].x, inset[j].y, 0).setColor(fill);
            out.addVertex(inset[i].x, inset[i].y, 0).setColor(fill);
        }
    }
}
