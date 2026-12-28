package com.nadilion.sculkplus.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

final class SculkWalkerModel extends EntityModel<SculkRenderer.State> {
    private final ModelPart head;
    private final ModelPart[] legs = new ModelPart[6];

    SculkWalkerModel() {
        super(createBody().bakeRoot());
        head = root.getChild("head");
        for (int i = 0; i < legs.length; i++) {
            legs[i] = root.getChild("leg" + i);
        }
    }

    private static LayerDefinition createBody() {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-6, -5, -4.5F, 12, 10, 9), PartPose.offsetAndRotation(0, 12, -1, -0.22F, 0, 0));
        root.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 20)
                .addBox(-5, -4, -3, 10, 8, 6), PartPose.offsetAndRotation(0, 14, 5.5F, -0.32F, 0, 0));
        root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 35)
                .addBox(-4, -3, -2.5F, 8, 6, 5), PartPose.offsetAndRotation(0, 16, 10, -0.4F, 0, 0));
        var head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 47)
                .addBox(-5, -4, -6, 10, 8, 7), PartPose.offset(0, 11, -5));
        for (int side = 0; side < 2; side++) {
            int sign = side == 0 ? -1 : 1;
            head.addOrReplaceChild("feeler" + side, CubeListBuilder.create().texOffs(44, 0)
                    .addBox(-0.5F, -6, -0.5F, 1, 6, 1),
                    PartPose.offsetAndRotation(sign * 4, -3, -2, -0.6F, 0, sign * 0.5F));
            head.addOrReplaceChild("jaw" + side, CubeListBuilder.create().texOffs(44, 8)
                    .addBox(-1, -1, -6, 2, 3, 6).texOffs(44, 18)
                    .addBox(sign < 0 ? -1 : -2, -1.5F, -8, 3, 2, 2),
                    PartPose.offsetAndRotation(sign * 3.5F, 2, -5, 0.22F, 0, 0));
            for (int pair = 0; pair < 3; pair++) {
                var hip = root.addOrReplaceChild("leg" + (pair * 2 + side), CubeListBuilder.create()
                        .texOffs(36, 24).mirror(side == 0).addBox(sign < 0 ? -6 : 0, -1.5F, -1.5F, 6, 3, 3),
                        PartPose.offsetAndRotation(sign * 4, 15, pair * 4 - 4, 0, sign * (1 - pair) * 0.65F, -sign * 0.4F));
                hip.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(36, 32)
                        .addBox(-1, -1, -1, 2, 10, 2).texOffs(46, 32).addBox(-0.5F, 9, -0.5F, 1, 3, 1),
                        PartPose.offsetAndRotation(sign * 6, 0, 0, 0, 0, sign * 0.15F));
            }
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SculkRenderer.State state) {
        super.setupAnim(state);
        float bite = Mth.sin(state.bite * Mth.PI);
        head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
        head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F + 0.25F * bite;
        head.z -= bite * 2;
        float gape = 0.16F + 0.08F * Mth.sin(state.ageInTicks * 0.14F) - 0.26F * bite;
        head.getChild("jaw0").yRot = gape;
        head.getChild("jaw1").yRot = -gape;
        // Alternate the middle foot on each side with the opposite front and rear feet.
        for (int i = 0; i < legs.length; i++) {
            int sign = i % 2 == 0 ? -1 : 1;
            float phase = state.walkAnimationPos * 0.9F + (i / 2 + i % 2) * Mth.PI;
            legs[i].yRot += sign * Mth.cos(phase) * state.walkAnimationSpeed * 0.45F;
            legs[i].zRot -= sign * Math.max(0, Mth.sin(phase)) * state.walkAnimationSpeed * 0.4F;
        }
    }
}
