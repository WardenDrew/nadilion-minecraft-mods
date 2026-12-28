package com.nadilion.xpstorage.client;

import com.nadilion.xpstorage.block.XpObeliskBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

final class XpObeliskRenderer implements BlockEntityRenderer<XpObeliskBlockEntity, XpObeliskRenderer.State> {
    private static final int SPIN_TICKS = 80;
    private final ItemModelResolver models;

    static final class State extends BlockEntityRenderState {
        final ItemStackRenderState gem = new ItemStackRenderState();
        float angle;
    }

    XpObeliskRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(XpObeliskBlockEntity obelisk, State state, float partialTick,
            Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(obelisk, state, partialTick, cameraPos, overlay);
        var level = obelisk.getLevel();
        models.updateForTopItem(state.gem, obelisk.getItem(0), ItemDisplayContext.FIXED, level, null,
                obelisk.getBlockPos().hashCode());
        state.angle = (float) (Math.TAU * (level.getGameTime() % SPIN_TICKS + partialTick) / SPIN_TICKS);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.gem.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 1.45 + 0.07 * Math.sin(2 * state.angle), 0.5);
        pose.rotate(Axis.YP, state.angle);
        pose.scale(0.55F, 0.55F, 0.55F);
        state.gem.submit(pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
