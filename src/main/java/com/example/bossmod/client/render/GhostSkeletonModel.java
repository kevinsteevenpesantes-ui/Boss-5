package com.example.bossmod.client.render;

import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

public class GhostSkeletonModel extends EntityModel<LivingEntityRenderState> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;

    public GhostSkeletonModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.tail1 = root.getChild("tail_1");
        this.tail2 = root.getChild("tail_2");
        this.tail3 = root.getChild("tail_3");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4.0f, 0.0f, -4.0f, 8.0f, 8.0f, 8.0f),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        head.addChild("aura_head",
                ModelPartBuilder.create().uv(0, 36).cuboid(-4.0f, 0.0f, -4.0f, 8.0f, 8.0f, 8.0f, new Dilation(1.5f)),
                ModelTransform.NONE);

        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create().uv(16, 16).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));
        body.addChild("aura_body",
                ModelPartBuilder.create().uv(32, 32).cuboid(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, new Dilation(1.5f)),
                ModelTransform.NONE);

        ModelPartData rightArm = root.addChild("right_arm",
                ModelPartBuilder.create().uv(40, 16).cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                ModelTransform.pivot(-5.0f, 2.0f, 0.0f));
        rightArm.addChild("sword_grip",
                ModelPartBuilder.create().uv(0, 52).cuboid(-0.5f, -11.0f, -1.5f, 1.0f, 1.0f, 3.0f),
                ModelTransform.NONE);
        rightArm.addChild("sword_guard",
                ModelPartBuilder.create().uv(8, 52).cuboid(-0.5f, -12.5f, -2.5f, 1.0f, 4.0f, 1.0f),
                ModelTransform.NONE);
        rightArm.addChild("sword_blade",
                ModelPartBuilder.create().uv(32, 48).cuboid(-0.5f, -11.0f, -14.5f, 1.0f, 2.0f, 12.0f),
                ModelTransform.NONE);

        root.addChild("left_arm",
                ModelPartBuilder.create().uv(40, 16).mirrored().cuboid(-1.0f, -10.0f, -1.0f, 2.0f, 12.0f, 2.0f),
                ModelTransform.pivot(5.0f, 2.0f, 0.0f));

        ModelPartData tail1 = root.addChild("tail_1",
                ModelPartBuilder.create().uv(0, 16).cuboid(-3.0f, -5.0f, -1.5f, 6.0f, 5.0f, 3.0f),
                ModelTransform.pivot(0.0f, 12.0f, 0.0f));
        tail1.addChild("aura_lower",
                ModelPartBuilder.create().uv(32, 32).cuboid(-4.0f, -12.0f, -2.0f, 8.0f, 12.0f, 4.0f, new Dilation(1.2f)),
                ModelTransform.NONE);

        ModelPartData tail2 = root.addChild("tail_2",
                ModelPartBuilder.create().uv(0, 24).cuboid(-2.0f, -4.0f, -1.0f, 4.0f, 4.0f, 2.0f),
                ModelTransform.pivot(0.0f, 17.0f, 0.0f));

        root.addChild("tail_3",
                ModelPartBuilder.create().uv(0, 32).cuboid(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
                ModelTransform.pivot(0.0f, 21.0f, 0.0f));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state);
        float age = state.age;
        this.head.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE;
        this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;

        this.rightArm.pitch = -1.1f + MathHelper.sin(age * 0.25f) * 0.15f;
        this.leftArm.pitch = -0.8f + MathHelper.cos(age * 0.25f) * 0.15f;

        this.tail1.pitch = 0.25f + MathHelper.sin(age * 0.2f) * 0.12f;
        this.tail2.pitch = 0.35f + MathHelper.sin(age * 0.2f - 0.7f) * 0.16f;
        this.tail3.pitch = 0.45f + MathHelper.sin(age * 0.2f - 1.4f) * 0.2f;
    }
}
