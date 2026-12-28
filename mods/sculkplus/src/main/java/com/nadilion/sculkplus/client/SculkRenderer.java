package com.nadilion.sculkplus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nadilion.sculkplus.entity.SculkMite;
import com.nadilion.sculkplus.entity.SculkWalker;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.endermite.EndermiteModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Mob;

final class SculkRenderer<T extends Mob> extends MobRenderer<T, SculkRenderer.State, EntityModel<? super SculkRenderer.State>> {
    private final Identifier texture;

    static final class State extends LivingEntityRenderState {
        float glow;
        float burrowDepth;
        float bite;
    }

    static SculkRenderer<SculkMite> mite(EntityRendererProvider.Context context) {
        return new SculkRenderer<>(context, new EndermiteModel(context.bakeLayer(ModelLayers.ENDERMITE)), "sculk_mite", 0.25F);
    }

    static SculkRenderer<SculkWalker> walker(EntityRendererProvider.Context context) {
        return new SculkRenderer<>(context, new SculkWalkerModel(), "sculk_walker", 0.75F);
    }

    private SculkRenderer(EntityRendererProvider.Context context, EntityModel<? super State> model, String name, float shadow) {
        super(context, model, shadow);
        texture = Identifier.fromNamespaceAndPath("ndln_sculkplus", "textures/entity/" + name + ".png");
        var glow = RenderTypes.eyes(Identifier.fromNamespaceAndPath("ndln_sculkplus", "textures/entity/" + name + "_glow.png"));
        addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector collector, int light, State state, float yaw, float pitch) {
                if (!state.isInvisible) {
                    collector.order(1).submitModel(getParentModel(), state, pose, glow, light,
                            OverlayTexture.NO_OVERLAY, ARGB.gray(state.glow), null, state.outlineColor);
                }
            }
        });
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return texture;
    }

    @Override
    public void extractRenderState(T mob, State state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        if (mob instanceof SculkMite mite) {
            float maturity = Math.min(1F, (float) mite.storedXp() / SculkMite.MATURITY_XP);
            state.glow = 0.35F + 0.65F * maturity;
            state.burrowDepth = mite.burrowDepth();
        } else {
            state.glow = 1;
            state.bite = mob.getSwingAnimation(partialTick);
        }
    }

    @Override
    protected float getShadowRadius(State state) {
        return super.getShadowRadius(state) * (1 - state.burrowDepth);
    }

    @Override
    protected void scale(State state, PoseStack pose) {
        pose.translate(0, 0.23F * state.burrowDepth, 0);
    }
}
