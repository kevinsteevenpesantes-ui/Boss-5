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
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class CobblestoneSpiderModel extends EntityModel<LivingEntityRenderState> {

    public static final EntityModelLayer LAYER_LOCATION =
            new EntityModelLayer(Identifier.of(BossMod.MOD_ID, "cobblestone_spider"), "main");

    private final ModelPart cabeza;
    private final ModelPart cuello;
    private final ModelPart abdomen;
    private final ModelPart pataIzq1;
    private final ModelPart pataIzq1Caida;
    private final ModelPart pataIzq2;
    private final ModelPart pataIzq2Caida;
    private final ModelPart pataIzq3;
    private final ModelPart pataIzq3Caida;
    private final ModelPart pataIzq4;
    private final ModelPart pataIzq4Caida;
    private final ModelPart pataDer1;
    private final ModelPart pataDer1Caida;
    private final ModelPart pataDer2;
    private final ModelPart pataDer2Caida;
    private final ModelPart pataDer3;
    private final ModelPart pataDer3Caida;
    private final ModelPart pataDer4;
    private final ModelPart pataDer4Caida;

    public CobblestoneSpiderModel(ModelPart root) {
        super(root);
        this.cabeza = root.getChild("cabeza");
        this.cuello = root.getChild("cuello");
        this.abdomen = root.getChild("abdomen");
        this.pataIzq1 = root.getChild("pata_izq_1");
        this.pataIzq1Caida = this.pataIzq1.getChild("pata_izq_1_caida");
        this.pataIzq2 = root.getChild("pata_izq_2");
        this.pataIzq2Caida = this.pataIzq2.getChild("pata_izq_2_caida");
        this.pataIzq3 = root.getChild("pata_izq_3");
        this.pataIzq3Caida = this.pataIzq3.getChild("pata_izq_3_caida");
        this.pataIzq4 = root.getChild("pata_izq_4");
        this.pataIzq4Caida = this.pataIzq4.getChild("pata_izq_4_caida");
        this.pataDer1 = root.getChild("pata_der_1");
        this.pataDer1Caida = this.pataDer1.getChild("pata_der_1_caida");
        this.pataDer2 = root.getChild("pata_der_2");
        this.pataDer2Caida = this.pataDer2.getChild("pata_der_2_caida");
        this.pataDer3 = root.getChild("pata_der_3");
        this.pataDer3Caida = this.pataDer3.getChild("pata_der_3_caida");
        this.pataDer4 = root.getChild("pata_der_4");
        this.pataDer4Caida = this.pataDer4.getChild("pata_der_4_caida");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        Dilation dilation = Dilation.NONE;

        ModelPartData cabeza = root.addChild("cabeza",
                ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-5.5F, -6.5F, -11.0F, 11.0F, 11.0F, 11.0F, dilation)
                        .uv(64, 34).cuboid(-6.0F, 3.5F, -12.5F, 2.0F, 2.0F, 4.0F, dilation)
                        .uv(76, 34).cuboid(4.0F, 3.5F, -12.5F, 2.0F, 2.0F, 4.0F, dilation),
                ModelTransform.pivot(0.0F, 12.0F, -4.0F));

        cabeza.addChild("cuerno_der_r1",
                ModelPartBuilder.create().uv(94, 24).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F, dilation),
                ModelTransform.of(2.5F, -8.5F, -6.5F, 0.2443F, 0.0F, -0.1745F));

        cabeza.addChild("cuerno_izq_r1",
                ModelPartBuilder.create().uv(82, 24).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F, dilation),
                ModelTransform.of(-2.5F, -8.5F, -6.5F, 0.2443F, 0.0F, 0.1745F));

        cabeza.addChild("colmillo_der_r1",
                ModelPartBuilder.create().uv(72, 24).cuboid(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, dilation),
                ModelTransform.of(2.5F, 5.0F, -11.5F, 0.1396F, 0.0F, 0.1396F));

        cabeza.addChild("colmillo_izq_r1",
                ModelPartBuilder.create().uv(64, 24).cuboid(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, dilation),
                ModelTransform.of(-2.5F, 5.0F, -11.5F, 0.1396F, 0.0F, -0.1396F));

        root.addChild("cuello",
                ModelPartBuilder.create().uv(44, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, dilation),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));

        ModelPartData abdomen = root.addChild("abdomen",
                ModelPartBuilder.create()
                        .uv(0, 24).cuboid(-7.0F, -5.0F, 0.0F, 14.0F, 11.0F, 17.0F, dilation)
                        .uv(100, 34).cuboid(-2.0F, 0.0F, 17.0F, 4.0F, 4.0F, 3.0F, dilation),
                ModelTransform.pivot(0.0F, 12.0F, 4.0F));

        abdomen.addChild("roca_der_r1",
                ModelPartBuilder.create().uv(82, 44).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, dilation),
                ModelTransform.of(8.0F, 1.5F, 10.0F, 0.0F, 0.3491F, 0.2094F));

        abdomen.addChild("roca_izq_r1",
                ModelPartBuilder.create().uv(64, 44).cuboid(-2.0F, -1.5F, -2.0F, 4.0F, 3.0F, 4.0F, dilation),
                ModelTransform.of(-8.0F, -0.5F, 7.0F, 0.0F, -0.2618F, -0.1745F));

        abdomen.addChild("espina_3_r1",
                ModelPartBuilder.create().uv(106, 24).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, -7.0F, 13.5F, -0.3142F, 0.0F, 0.0F));

        abdomen.addChild("espina_2_r1",
                ModelPartBuilder.create().uv(94, 24).cuboid(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, -7.5F, 8.5F, -0.2443F, 0.0F, 0.0F));

        abdomen.addChild("espina_1_r1",
                ModelPartBuilder.create().uv(82, 24).cuboid(-1.5F, -2.0F, -1.5F, 3.0F, 4.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, -7.0F, 3.5F, -0.1745F, 0.0F, 0.0F));

        ModelPartData pataIzq1 = root.addChild("pata_izq_1",
                ModelPartBuilder.create(),
                ModelTransform.of(-4.0F, 12.0F, -1.5F, 0.0F, -0.6981F, 0.0F));
        pataIzq1.addChild("pata_izq_1_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(-22.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));

        ModelPartData pataIzq2 = root.addChild("pata_izq_2",
                ModelPartBuilder.create(),
                ModelTransform.of(-4.0F, 12.0F, 0.0F, 0.0F, -0.2618F, 0.0F));
        pataIzq2.addChild("pata_izq_2_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(-22.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));

        ModelPartData pataIzq3 = root.addChild("pata_izq_3",
                ModelPartBuilder.create(),
                ModelTransform.of(-4.0F, 12.0F, 1.5F, 0.0F, 0.2618F, 0.0F));
        pataIzq3.addChild("pata_izq_3_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(-22.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));

        ModelPartData pataIzq4 = root.addChild("pata_izq_4",
                ModelPartBuilder.create(),
                ModelTransform.of(-4.0F, 12.0F, 3.0F, 0.0F, 0.6981F, 0.0F));
        pataIzq4.addChild("pata_izq_4_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(-22.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5585F));

        ModelPartData pataDer1 = root.addChild("pata_der_1",
                ModelPartBuilder.create(),
                ModelTransform.of(4.0F, 12.0F, -1.5F, 0.0F, 0.6981F, 0.0F));
        pataDer1.addChild("pata_der_1_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(0.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));

        ModelPartData pataDer2 = root.addChild("pata_der_2",
                ModelPartBuilder.create(),
                ModelTransform.of(4.0F, 12.0F, 0.0F, 0.0F, 0.2618F, 0.0F));
        pataDer2.addChild("pata_der_2_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(0.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));

        ModelPartData pataDer3 = root.addChild("pata_der_3",
                ModelPartBuilder.create(),
                ModelTransform.of(4.0F, 12.0F, 1.5F, 0.0F, -0.2618F, 0.0F));
        pataDer3.addChild("pata_der_3_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(0.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));

        ModelPartData pataDer4 = root.addChild("pata_der_4",
                ModelPartBuilder.create(),
                ModelTransform.of(4.0F, 12.0F, 3.0F, 0.0F, -0.6981F, 0.0F));
        pataDer4.addChild("pata_der_4_caida",
                ModelPartBuilder.create().uv(76, 0).cuboid(0.0F, -1.5F, -1.5F, 22.0F, 3.0F, 3.0F, dilation),
                ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5585F));

        return TexturedModelData.of(modelData, 128, 64);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state);
        this.cabeza.yaw = state.yawDegrees * ((float) Math.PI / 180.0F);
        this.cabeza.pitch = state.pitch * ((float) Math.PI / 180.0F);

        float legWaveA = (float) Math.sin(state.age * 0.6662F) * 0.35F;
        float legWaveB = (float) Math.cos(state.age * 0.6662F) * 0.35F;

        this.pataIzq1.yaw = -0.6981F + legWaveA;
        this.pataIzq2.yaw = -0.2618F - legWaveB;
        this.pataIzq3.yaw = 0.2618F + legWaveA;
        this.pataIzq4.yaw = 0.6981F - legWaveB;

        this.pataDer1.yaw = 0.6981F - legWaveA;
        this.pataDer2.yaw = 0.2618F + legWaveB;
        this.pataDer3.yaw = -0.2618F - legWaveA;
        this.pataDer4.yaw = -0.6981F + legWaveB;
    }
}
```[cite: 11]

### Cómo conectarlo para que use tu modelo y tu textura `128 x 64`

* **1. `CobblestoneSpiderRenderer.java`:** Haz que extienda `MobEntityRenderer<CobblestoneSpiderEntity, LivingEntityRenderState, CobblestoneSpiderModel>` (ajusta el import de `CobblestoneSpiderEntity` según el paquete donde tengas tu clase de entidad de araña) y apunte a `textures/entity/cobblestone_spider.png` (asegúrate de subir tu PNG de `128 x 64` con ese nombre o cambiar la ruta a `textures/entity/arana_cobblestone_sombras1.png`)[cite: 10, 11].
* **2. `BossModClient.java`:** Registra la capa en `onInitializeClient()`:
  ```java
  EntityModelLayerRegistry.registerModelLayer(
          CobblestoneSpiderModel.LAYER_LOCATION,
          CobblestoneSpiderModel::getTexturedModelData
  );
