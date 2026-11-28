package com.example.bossmod.client.render;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

public class ConsumedDarkSkeletonModel extends EntityModel<LivingEntityRenderState> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public ConsumedDarkSkeletonModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        root.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, 0.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        root.addChild("body",
                ModelPartBuilder.create().uv(16, 16).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        root.addChild("right_arm",
                ModelPartBuilder.create().uv(40, 16).cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                ModelTransform.pivot(-5.0f, 2.0f, 0.0f));
        root.addChild("left_arm",
                ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                ModelTransform.pivot(5.0f, 2.0f, 0.0f));
        root.addChild("right_leg",
                ModelPartBuilder.create().uv(0, 16).cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                ModelTransform.pivot(-2.0f, 12.0f, 0.0f));
        root.addChild("left_leg",
                ModelPartBuilder.create().uv(0, 16).mirrored().cuboid(-1.0f, 0.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                ModelTransform.pivot(2.0f, 12.0f, 0.0f));

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state);
        float swing = state.limbSwingAnimationProgress;
        float amount = state.limbSwingAmplitude;

        this.head.yaw = state.yaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;

        this.rightLeg.pitch = MathHelper.cos(swing * 1.2f) * 1.3f * amount;
        this.leftLeg.pitch = MathHelper.cos(swing * 1.2f + MathHelper.PI) * 1.3f * amount;
        this.rightArm.pitch = -1.3f + MathHelper.cos(swing * 1.2f) * 0.4f * amount;
        this.leftArm.pitch = -1.3f + MathHelper.cos(swing * 1.2f + MathHelper.PI) * 0.4f * amount;
    }
}
