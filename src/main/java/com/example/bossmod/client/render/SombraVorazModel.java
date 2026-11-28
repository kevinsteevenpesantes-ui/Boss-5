package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import com.example.bossmod.entity.SombraVorazEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.List;

public class SombraVorazModel extends EntityModel<SombraVorazRenderState> {

    public static final EntityModelLayer LAYER_LOCATION =
            new EntityModelLayer(Identifier.of(BossMod.MOD_ID, "sombra_voraz"), "main");

    private final ModelPart root;
    private final ModelPart legR;
    private final ModelPart legL;
    private final ModelPart body;
    private final ModelPart robe;
    private final ModelPart pauldronR;
    private final ModelPart pauldronL;
    private final ModelPart head;
    private final ModelPart browCrest;
    private final ModelPart horns;
    private final ModelPart hornSpikes;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart blade;
    private final ModelPart bladeEdge;

    public SombraVorazModel(ModelPart root) {
        super(root);
        this.root = root;
        this.legR = root.getChild("leg_r");
        this.legL = root.getChild("leg_l");
        this.body = root.getChild("body");
        this.robe = this.body.getChild("robe");
        this.pauldronR = this.body.getChild("shoulder_pauldron_r");
        this.pauldronL = this.body.getChild("shoulder_pauldron_l");
        this.head = this.body.getChild("head");
        this.browCrest = this.head.getChild("brow_crest");
        this.horns = this.head.getChild("horns");
        this.hornSpikes = this.head.getChild("horn_spikes");
        this.armR = this.body.getChild("arm_r");
        this.armL = this.body.getChild("arm_l");
        this.blade = this.armL.getChild("blade");
        this.bladeEdge = this.armL.getChild("blade_edge");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData rootData = modelData.getRoot();
        float s = 0.0625f;

        rootData.addChild("leg_r",
                ModelPartBuilder.create().uv(0, 64).cuboid(-44 * s, -128 * s, -20 * s, 34 * s, 128 * s, 40 * s),
                ModelTransform.pivot(-27 * s, 128 * s, 0));

        rootData.addChild("leg_l",
                ModelPartBuilder.create().uv(0, 64).cuboid(10 * s, -128 * s, -20 * s, 34 * s, 128 * s, 40 * s),
                ModelTransform.pivot(27 * s, 128 * s, 0));

        ModelPartData bodyData = rootData.addChild("body",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0, 128 * s, 0));

        bodyData.addChild("robe",
                ModelPartBuilder.create().uv(0, 36).cuboid(-60 * s, -38 * s, -34 * s, 120 * s, 158 * s, 68 * s),
                ModelTransform.pivot(0, 0, 0));

        bodyData.addChild("shoulder_pauldron_r",
                ModelPartBuilder.create().uv(36, 36).cuboid(-106 * s, 0, -30 * s, 52 * s, 36 * s, 60 * s),
                ModelTransform.pivot(-78 * s, 96 * s, 0));

        bodyData.addChild("shoulder_pauldron_l",
                ModelPartBuilder.create().uv(36, 36).cuboid(54 * s, 0, -30 * s, 52 * s, 36 * s, 60 * s),
                ModelTransform.pivot(78 * s, 96 * s, 0));

        ModelPartData headData = bodyData.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-34 * s, -6 * s, -44 * s, 68 * s, 56 * s, 70 * s),
                ModelTransform.pivot(0, 120 * s, -16 * s));

        headData.addChild("brow_crest",
                ModelPartBuilder.create().uv(0, 17).cuboid(-40 * s, 28 * s, -48 * s, 80 * s, 16 * s, 20 * s),
                ModelTransform.NONE);

        headData.addChild("horns",
                ModelPartBuilder.create().uv(0, 17).cuboid(-112 * s, 30 * s, -30 * s, 224 * s, 42 * s, 32 * s),
                ModelTransform.NONE);

        headData.addChild("horn_spikes",
                ModelPartBuilder.create().uv(0, 17).cuboid(-124 * s, 46 * s, -22 * s, 248 * s, 18 * s, 16 * s),
                ModelTransform.NONE);

        bodyData.addChild("arm_r",
                ModelPartBuilder.create().uv(36, 36).cuboid(-98 * s, -122 * s, -24 * s, 40 * s, 130 * s, 48 * s),
                ModelTransform.pivot(-78 * s, 96 * s, 0));

        ModelPartData armLData = bodyData.addChild("arm_l",
                ModelPartBuilder.create().uv(36, 36).cuboid(58 * s, -122 * s, -24 * s, 40 * s, 130 * s, 48 * s),
                ModelTransform.pivot(78 * s, 96 * s, 0));

        armLData.addChild("blade",
                ModelPartBuilder.create().uv(16, 64).cuboid(60 * s, -240 * s, -18 * s, 36 * s, 122 * s, 36 * s),
                ModelTransform.NONE);

        armLData.addChild("blade_edge",
                ModelPartBuilder.create().uv(16, 64).cuboid(66 * s, -258 * s, -10 * s, 24 * s, 20 * s, 20 * s),
                ModelTransform.NONE);

        return TexturedModelData.of(modelData, 64, 128);
    }

    @Override
    public void setAngles(SombraVorazRenderState state) {
        super.setAngles(state);
        resetTransforms();

        float age = state.age;
        float limbSwing = state.limbSwingAnimationProgress;
        float limbAmount = state.limbSwingAmplitude;

        this.head.yaw = state.yaw * MathHelper.RADIANS_PER_DEGREE * 0.45f;
        this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE * 0.45f;

        float breath = MathHelper.sin(age * 0.14f);
        this.robe.pitch = breath * 0.035f;
        this.robe.roll = MathHelper.cos(age * 0.09f) * 0.03f;
        this.horns.roll = breath * 0.045f;
        this.hornSpikes.roll = -breath * 0.045f;
        this.browCrest.pitch = -breath * 0.035f;

        this.legR.pitch = MathHelper.cos(limbSwing * 0.75f) * 1.15f * limbAmount;
        this.legL.pitch = MathHelper.cos(limbSwing * 0.75f + MathHelper.PI) * 1.15f * limbAmount;
        this.armR.pitch = MathHelper.cos(limbSwing * 0.75f + MathHelper.PI) * 0.6f * limbAmount;
        this.armL.pitch = MathHelper.cos(limbSwing * 0.75f) * 0.6f * limbAmount;
        this.pauldronR.pitch = this.armR.pitch * 0.7f;
        this.pauldronL.pitch = this.armL.pitch * 0.7f;

        int anim = state.animState;
        float progress = 1.0f - MathHelper.clamp(state.animTicks / 12.0f, 0.0f, 1.0f);

        if (anim == SombraVorazEntity.ANIM_MELEE_CLEAVE) {
            if (progress < 0.3f) {
                float p = progress / 0.3f;
                this.body.yaw = -0.7f * p;
                this.armL.pitch = -1.7f * p;
                this.blade.roll = 0.55f * p;
                this.bladeEdge.roll = 0.55f * p;
                this.armR.pitch = 0.5f * p;
            } else {
                float p = (progress - 0.3f) / 0.7f;
                float swing = MathHelper.sin(p * MathHelper.PI);
                this.body.yaw = MathHelper.lerp(swing, -0.7f, 0.9f);
                this.body.pitch = 0.28f * swing;
                this.armL.pitch = MathHelper.lerp(swing, -1.7f, 1.3f);
                this.blade.roll = -0.45f * swing;
                this.bladeEdge.roll = -0.45f * swing;
                this.armR.pitch = -0.55f * swing;
                this.head.pitch += 0.22f * swing;
            }
        } else if (anim == SombraVorazEntity.ANIM_RANGED_VOLLEY) {
            float pulse = MathHelper.sin(progress * MathHelper.PI);
            this.body.pitch = -0.18f * pulse;
            this.head.pitch = -0.38f * pulse;
            this.armR.pitch = -1.4f * pulse;
            this.armL.pitch = -1.4f * pulse;
            this.pauldronR.pitch = -1.15f * pulse;
            this.pauldronL.pitch = -1.15f * pulse;
        } else if (anim == SombraVorazEntity.ANIM_SUMMON) {
            float lift = MathHelper.sin(progress * MathHelper.PI);
            this.body.pitch = -0.22f * lift;
            this.head.pitch = -0.48f * lift;
            this.armR.pitch = -2.35f * lift;
            this.armL.pitch = -2.35f * lift;
            this.armR.roll = 0.42f * lift;
            this.armL.roll = -0.42f * lift;
        } else if (anim == SombraVorazEntity.ANIM_EXHAUSTED || state.exhausted) {
            float pant = MathHelper.sin(age * 0.28f);
            this.body.pitch = 0.4f + pant * 0.045f;
            this.head.pitch = 0.48f + pant * 0.065f;
            this.armR.pitch = 0.38f + pant * 0.055f;
            this.armL.pitch = 0.45f + pant * 0.055f;
            this.pauldronR.pitch = 0.32f;
            this.pauldronL.pitch = 0.32f;
            this.blade.pitch = 0.28f;
            this.bladeEdge.pitch = 0.28f;
        }
    }

    private void resetTransforms() {
        for (ModelPart part : List.of(
                root, legR, legL, body, robe, pauldronR, pauldronL,
                head, browCrest, horns, hornSpikes, armR, armL, blade, bladeEdge
        )) {
            part.pitch = 0.0f;
            part.yaw = 0.0f;
            part.roll = 0.0f;
        }
    }
}
