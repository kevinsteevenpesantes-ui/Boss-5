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

        // Piernas gruesas y firmes
        rootData.addChild("leg_r",
                ModelPartBuilder.create().uv(0, 64).cuboid(-7.0f, -16.0f, -7.0f, 14.0f, 16.0f, 14.0f),
                ModelTransform.pivot(-8.5f, 24.0f, 0.0f));

        rootData.addChild("leg_l",
                ModelPartBuilder.create().uv(0, 64).mirrored().cuboid(-7.0f, -16.0f, -7.0f, 14.0f, 16.0f, 14.0f),
                ModelTransform.pivot(8.5f, 24.0f, 0.0f));

        // Torso robusto y ancho
        ModelPartData bodyData = rootData.addChild("body",
                ModelPartBuilder.create(),
                ModelTransform.pivot(0.0f, 8.0f, 0.0f));

        bodyData.addChild("robe",
                ModelPartBuilder.create().uv(0, 32).cuboid(-16.0f, -18.0f, -11.0f, 32.0f, 20.0f, 22.0f),
                ModelTransform.pivot(0.0f, 0.0f, 0.0f));

        // Hombreras masivas
        bodyData.addChild("shoulder_pauldron_r",
                ModelPartBuilder.create().uv(56, 32).cuboid(-14.0f, -6.0f, -12.0f, 16.0f, 12.0f, 24.0f),
                ModelTransform.pivot(-16.0f, -15.0f, 0.0f));

        bodyData.addChild("shoulder_pauldron_l",
                ModelPartBuilder.create().uv(56, 32).mirrored().cuboid(-2.0f, -6.0f, -12.0f, 16.0f, 12.0f, 24.0f),
                ModelTransform.pivot(16.0f, -15.0f, 0.0f));

        // Cabeza imponente con cresta y cuernos
        ModelPartData headData = bodyData.addChild("head",
                ModelPartBuilder.create().uv(0, 0).cuboid(-8.0f, -14.0f, -10.0f, 16.0f, 14.0f, 16.0f),
                ModelTransform.pivot(0.0f, -18.0f, -2.0f));

        headData.addChild("brow_crest",
                ModelPartBuilder.create().uv(64, 0).cuboid(-9.0f, -16.0f, -12.0f, 18.0f, 5.0f, 6.0f),
                ModelTransform.NONE);

        headData.addChild("horns",
                ModelPartBuilder.create().uv(64, 12).cuboid(-24.0f, -22.0f, -5.0f, 48.0f, 9.0f, 8.0f),
                ModelTransform.NONE);

        headData.addChild("horn_spikes",
                ModelPartBuilder.create().uv(64, 24).cuboid(-28.0f, -25.0f, -3.0f, 56.0f, 5.0f, 5.0f),
                ModelTransform.NONE);

        // Brazos pesados y cuchilla colosal
        bodyData.addChild("arm_r",
                ModelPartBuilder.create().uv(0, 96).cuboid(-11.0f, -2.0f, -7.0f, 12.0f, 22.0f, 14.0f),
                ModelTransform.pivot(-17.0f, -12.0f, 0.0f));

        ModelPartData armLData = bodyData.addChild("arm_l",
                ModelPartBuilder.create().uv(0, 96).mirrored().cuboid(-1.0f, -2.0f, -7.0f, 12.0f, 22.0f, 14.0f),
                ModelTransform.pivot(17.0f, -12.0f, 0.0f));

        armLData.addChild("blade",
                ModelPartBuilder.create().uv(56, 72).cuboid(3.0f, -24.0f, -4.0f, 7.0f, 34.0f, 8.0f),
                ModelTransform.NONE);

        armLData.addChild("blade_edge",
                ModelPartBuilder.create().uv(88, 72).cuboid(4.5f, -32.0f, -2.5f, 4.0f, 10.0f, 5.0f),
                ModelTransform.NONE);

        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(SombraVorazRenderState state) {
        super.setAngles(state);
        resetModelTransforms();

        float age = state.age;
        float limbSwing = age * 0.75f;
        float limbAmount = state.exhausted ? 0.0f : 0.85f;

        this.head.yaw = 0.0f;
        this.head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE * 0.45f;

        // Respiración amenazante y oscilación de cuernos/capa
        float breath = MathHelper.sin(age * 0.16f);
        this.robe.pitch = breath * 0.045f;
        this.robe.roll = MathHelper.cos(age * 0.11f) * 0.035f;
        this.horns.roll = breath * 0.055f;
        this.hornSpikes.roll = -breath * 0.055f;
        this.browCrest.pitch = -breath * 0.04f;

        // Zancada pesada
        this.legR.pitch = MathHelper.cos(limbSwing * 0.8f) * 1.1f * limbAmount;
        this.legL.pitch = MathHelper.cos(limbSwing * 0.8f + MathHelper.PI) * 1.1f * limbAmount;
        this.armR.pitch = MathHelper.cos(limbSwing * 0.8f + MathHelper.PI) * 0.65f * limbAmount;
        this.armL.pitch = MathHelper.cos(limbSwing * 0.8f) * 0.65f * limbAmount;
        this.pauldronR.pitch = this.armR.pitch * 0.65f;
        this.pauldronL.pitch = this.armL.pitch * 0.65f;

        int anim = state.animState;
        float progress = 1.0f - MathHelper.clamp(state.animTicks / 10.0f, 0.0f, 1.0f);

        if (anim == SombraVorazEntity.ANIM_MELEE_CLEAVE) {
            if (progress < 0.35f) {
                float p = progress / 0.35f;
                this.body.yaw = -0.85f * p;
                this.body.pitch = -0.15f * p;
                this.armL.pitch = -2.1f * p;
                this.armR.pitch = 0.65f * p;
                this.blade.roll = 0.65f * p;
                this.bladeEdge.roll = 0.65f * p;
            } else {
                float p = (progress - 0.35f) / 0.65f;
                float swing = MathHelper.sin(p * MathHelper.PI);
                this.body.yaw = MathHelper.lerp(swing, -0.85f, 1.05f);
                this.body.pitch = 0.38f * swing;
                this.armL.pitch = MathHelper.lerp(swing, -2.1f, 1.45f);
                this.armR.pitch = -0.75f * swing;
                this.pauldronL.pitch = -0.5f * swing;
                this.blade.roll = -0.55f * swing;
                this.bladeEdge.roll = -0.55f * swing;
                this.head.pitch += 0.25f * swing;
            }
        } else if (anim == SombraVorazEntity.ANIM_RANGED_VOLLEY) {
            float pulse = MathHelper.sin(progress * MathHelper.PI);
            this.body.pitch = -0.24f * pulse;
            this.body.yaw = MathHelper.sin(age * 0.8f) * 0.25f * pulse;
            this.head.pitch = -0.45f * pulse;
            this.armR.pitch = -1.65f * pulse;
            this.armL.pitch = -1.65f * pulse;
            this.pauldronR.pitch = -1.25f * pulse;
            this.pauldronL.pitch = -1.25f * pulse;
            this.horns.roll += 0.12f * pulse;
        } else if (anim == SombraVorazEntity.ANIM_SUMMON) {
            float lift = MathHelper.sin(progress * MathHelper.PI);
            this.body.pitch = -0.28f * lift;
            this.head.pitch = -0.55f * lift;
            this.armR.pitch = -2.55f * lift;
            this.armL.pitch = -2.55f * lift;
            this.armR.roll = 0.52f * lift;
            this.armL.roll = -0.52f * lift;
            this.blade.roll = 0.45f * lift;
            this.bladeEdge.roll = 0.45f * lift;
        } else if (anim == SombraVorazEntity.ANIM_EXHAUSTED || state.exhausted) {
            float pant = MathHelper.sin(age * 0.32f);
            this.body.pitch = 0.48f + pant * 0.055f;
            this.head.pitch = 0.55f + pant * 0.075f;
            this.armR.pitch = 0.45f + pant * 0.06f;
            this.armL.pitch = 0.52f + pant * 0.06f;
            this.pauldronR.pitch = 0.36f;
            this.pauldronL.pitch = 0.36f;
            this.blade.pitch = 0.35f;
            this.bladeEdge.pitch = 0.35f;
        }
    }

    private void resetModelTransforms() {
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
