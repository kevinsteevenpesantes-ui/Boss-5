package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.util.Identifier;

public class MiniBossOscuroModel extends EntityModel<BipedEntityRenderState> {

    public static final EntityModelLayer LAYER_LOCATION =
            new EntityModelLayer(Identifier.of(BossMod.MOD_ID, "mini_boss_oscuro"), "main");

    private final ModelPart pelvis;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightLeg;
    private final ModelPart rightShin;
    private final ModelPart leftLeg;
    private final ModelPart leftShin;

    public MiniBossOscuroModel(ModelPart root) {
        super(root);
        this.pelvis = root.getChild("pelvis");
        this.torso = this.pelvis.getChild("torso");
        this.head = this.torso.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.rightArm = this.torso.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_forearm");
        this.leftArm = this.torso.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_forearm");
        this.rightLeg = this.pelvis.getChild("right_leg");
        this.rightShin = this.rightLeg.getChild("right_shin");
        this.leftLeg = this.pelvis.getChild("left_leg");
        this.leftShin = this.leftLeg.getChild("left_shin");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        Dilation dilation = Dilation.NONE;

        ModelPartData pelvis = root.addChild("pelvis",
                ModelPartBuilder.create()
                        .uv(0, 59)
                        .cuboid(-9.0F, -3.0F, -6.0F, 18.0F, 5.0F, 12.0F, dilation),
                ModelTransform.pivot(0.0F, -4.0F, 0.0F));

        ModelPartData torso = pelvis.addChild("torso",
                ModelPartBuilder.create()
                        .uv(40, 34)
                        .cuboid(-9.0F, -12.0F, -5.0F, 18.0F, 12.0F, 10.0F, dilation)
                        .uv(0, 0)
                        .cuboid(-15.0F, -28.0F, -8.0F, 30.0F, 18.0F, 16.0F, dilation)
                        .uv(192, 59)
                        .cuboid(-4.0F, -22.0F, -10.0F, 8.0F, 8.0F, 2.0F, dilation),
                ModelTransform.pivot(0.0F, -2.0F, 0.0F));

        torso.addChild("back_spike_3_r1",
                ModelPartBuilder.create()
                        .uv(244, 59)
                        .cuboid(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, dilation),
                ModelTransform.of(0.0F, -25.0F, 7.0F, -0.6109F, 0.0F, 0.0F));

        torso.addChild("back_spike_2_r1",
                ModelPartBuilder.create()
                        .uv(180, 59)
                        .cuboid(-1.5F, -8.0F, -1.5F, 3.0F, 8.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, -20.0F, 7.0F, -0.6109F, 0.0F, 0.0F));

        torso.addChild("back_spike_1_r1",
                ModelPartBuilder.create()
                        .uv(168, 59)
                        .cuboid(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, -14.0F, 7.0F, -0.6109F, 0.0F, 0.0F));

        ModelPartData head = torso.addChild("head",
                ModelPartBuilder.create()
                        .uv(176, 0)
                        .cuboid(-7.0F, -12.0F, -10.0F, 14.0F, 12.0F, 14.0F, dilation),
                ModelTransform.pivot(0.0F, -28.0F, 0.0F));

        head.addChild("left_horn_2_r1",
                ModelPartBuilder.create()
                        .uv(224, 59)
                        .mirrored()
                        .cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, dilation),
                ModelTransform.of(-9.458F, -15.344F, -2.0F, 0.0F, 0.0F, 0.1745F));

        head.addChild("left_horn_1_r1",
                ModelPartBuilder.create()
                        .uv(212, 59)
                        .mirrored()
                        .cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation),
                ModelTransform.of(-6.5F, -9.0F, -2.0F, 0.0F, 0.0F, -0.4363F));

        head.addChild("right_horn_2_r1",
                ModelPartBuilder.create()
                        .uv(224, 59)
                        .cuboid(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, dilation),
                ModelTransform.of(9.458F, -15.344F, -2.0F, 0.0F, 0.0F, -0.1745F));

        head.addChild("right_horn_1_r1",
                ModelPartBuilder.create()
                        .uv(212, 59)
                        .cuboid(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation),
                ModelTransform.of(6.5F, -9.0F, -2.0F, 0.0F, 0.0F, 0.4363F));

        head.addChild("jaw",
                ModelPartBuilder.create()
                        .uv(60, 59)
                        .cuboid(-6.0F, 0.0F, -10.0F, 12.0F, 4.0F, 13.0F, dilation),
                ModelTransform.pivot(0.0F, -1.0F, -1.0F));

        ModelPartData rightArm = torso.addChild("right_arm",
                ModelPartBuilder.create()
                        .uv(96, 34)
                        .cuboid(-5.0F, -6.0F, -7.0F, 10.0F, 8.0F, 14.0F, dilation)
                        .uv(140, 0)
                        .cuboid(-4.0F, 0.0F, -5.0F, 8.0F, 18.0F, 10.0F, dilation),
                ModelTransform.pivot(19.0F, -26.0F, 0.0F));

        rightArm.addChild("right_shoulder_spike_2_r1",
                ModelPartBuilder.create()
                        .uv(0, 76)
                        .cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F, dilation),
                ModelTransform.of(-2.0F, -6.0F, 4.0F, -0.3491F, 0.0F, 0.0F));

        rightArm.addChild("right_shoulder_spike_1_r1",
                ModelPartBuilder.create()
                        .uv(156, 59)
                        .cuboid(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F, dilation),
                ModelTransform.of(2.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.5236F));

        ModelPartData rightForearm = rightArm.addChild("right_forearm",
                ModelPartBuilder.create()
                        .uv(92, 0)
                        .cuboid(-6.0F, 0.0F, -6.0F, 12.0F, 20.0F, 12.0F, dilation)
                        .uv(144, 34)
                        .cuboid(-7.0F, 20.0F, -7.0F, 14.0F, 8.0F, 14.0F, dilation),
                ModelTransform.pivot(0.0F, 18.0F, 0.0F));

        rightForearm.addChild("right_claw_3_r1",
                ModelPartBuilder.create()
                        .uv(232, 59)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation)
                        .cuboid(2.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation)
                        .cuboid(6.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation),
                ModelTransform.of(-4.0F, 28.0F, -5.0F, -0.3491F, 0.0F, 0.0F));

        ModelPartData leftArm = torso.addChild("left_arm",
                ModelPartBuilder.create()
                        .uv(96, 34)
                        .mirrored()
                        .cuboid(-5.0F, -6.0F, -7.0F, 10.0F, 8.0F, 14.0F, dilation)
                        .uv(140, 0)
                        .cuboid(-4.0F, 0.0F, -5.0F, 8.0F, 18.0F, 10.0F, dilation),
                ModelTransform.pivot(-19.0F, -26.0F, 0.0F));

        leftArm.addChild("left_shoulder_spike_2_r1",
                ModelPartBuilder.create()
                        .uv(0, 76)
                        .mirrored()
                        .cuboid(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F, dilation),
                ModelTransform.of(2.0F, -6.0F, 4.0F, -0.3491F, 0.0F, 0.0F));

        leftArm.addChild("left_shoulder_spike_1_r1",
                ModelPartBuilder.create()
                        .uv(156, 59)
                        .mirrored()
                        .cuboid(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F, dilation),
                ModelTransform.of(-2.0F, -6.0F, 0.0F, 0.0F, 0.0F, -0.5236F));

        ModelPartData leftForearm = leftArm.addChild("left_forearm",
                ModelPartBuilder.create()
                        .uv(92, 0)
                        .mirrored()
                        .cuboid(-6.0F, 0.0F, -6.0F, 12.0F, 20.0F, 12.0F, dilation)
                        .uv(144, 34)
                        .cuboid(-7.0F, 20.0F, -7.0F, 14.0F, 8.0F, 14.0F, dilation),
                ModelTransform.pivot(0.0F, 18.0F, 0.0F));

        leftForearm.addChild("left_claw_3_r1",
                ModelPartBuilder.create()
                        .uv(232, 59)
                        .mirrored()
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation)
                        .cuboid(-5.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation)
                        .cuboid(-9.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, dilation),
                ModelTransform.of(4.0F, 28.0F, -5.0F, -0.3491F, 0.0F, 0.0F));

        ModelPartData rightLeg = pelvis.addChild("right_leg",
                ModelPartBuilder.create()
                        .uv(0, 34)
                        .cuboid(-5.0F, 0.0F, -5.0F, 10.0F, 15.0F, 10.0F, dilation),
                ModelTransform.pivot(8.0F, -2.0F, 0.0F));

        rightLeg.addChild("right_shin",
                ModelPartBuilder.create()
                        .uv(200, 34)
                        .cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 11.0F, 8.0F, dilation)
                        .uv(110, 59)
                        .cuboid(-5.0F, 11.0F, -8.0F, 10.0F, 4.0F, 13.0F, dilation)
                        .uv(8, 76)
                        .cuboid(-5.0F, 12.0F, -11.0F, 10.0F, 3.0F, 3.0F, dilation),
                ModelTransform.pivot(0.0F, 15.0F, 0.0F));

        ModelPartData leftLeg = pelvis.addChild("left_leg",
                ModelPartBuilder.create()
                        .uv(0, 34)
                        .mirrored()
                        .cuboid(-5.0F, 0.0F, -5.0F, 10.0F, 15.0F, 10.0F, dilation),
                ModelTransform.pivot(-8.0F, -2.0F, 0.0F));

        leftLeg.addChild("left_shin",
                ModelPartBuilder.create()
                        .uv(200, 34)
                        .mirrored()
                        .cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 11.0F, 8.0F, dilation)
                        .uv(110, 59)
                        .cuboid(-5.0F, 11.0F, -8.0F, 10.0F, 4.0F, 13.0F, dilation)
                        .uv(8, 76)
                        .cuboid(-5.0F, 12.0F, -11.0F, 10.0F, 3.0F, 3.0F, dilation),
                ModelTransform.pivot(0.0F, 15.0F, 0.0F));

        return TexturedModelData.of(modelData, 256, 128);
    }

    @Override
    public void setAngles(BipedEntityRenderState state) {
        super.setAngles(state);
        this.head.yaw = state.yawDegrees * ((float) Math.PI / 180.0F);
        this.head.pitch = state.pitch * ((float) Math.PI / 180.0F);

        float swing = (float) Math.sin(state.age * 0.25F) * 0.25F;
        this.rightLeg.pitch = swing;
        this.leftLeg.pitch = -swing;
        this.rightArm.pitch = -swing * 0.6F;
        this.leftArm.pitch = swing * 0.6F;
    }
}
```[cite: 7, 8]

Pégalo en `src/main/java/com/example/bossmod/client/render/MiniBossOscuroModel.java`, haz *commit* y revisa el resultado de `gradle build --no-daemon`[cite: 9, 10]. Si el compilador señala algún método o campo en concreto, pégalo aquí y lo ajustamos.